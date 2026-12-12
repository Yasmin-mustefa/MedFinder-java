package medfinder.repository.file;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import medfinder.exception.DataStorageException;
import medfinder.model.Administrator;
import medfinder.model.Pharmacist;
import medfinder.model.Role;
import medfinder.model.User;
import medfinder.repository.UserRepository;

/**
 * Stores users in a CSV file and  keeps the loaded users in memory.
 *
 * <p>The repository also maps CSV rows to user objects. A role determines
 * whether a loaded account is a {@link Pharmacist} or an {@link Administrator}.
 */
public class FileUserRepository implements UserRepository, RowMapper<User> {

    private final Path path;
    private final CsvFile csvFile;
    private final List<User> users;

    /**
     * Reads and maps every valid user row from the given CSV file.
     *
     * @param path the users CSV path
     * @param csvFile the CSV reader and writer
     * @throws DataStorageException if the file cannot be read
     */
    public FileUserRepository(Path path, CsvFile csvFile) {
        this.path = path;
        this.csvFile = csvFile;
        this.users = new ArrayList<>();
        try {
            this.users.addAll(mapAll(csvFile.read(path)));
        } catch (IOException e) {
            throw new DataStorageException("Could not read user data from " + path + ".", e);
        }
    }

    /**
     * Gives the user CSV columns in their required order.
     *
     * @return a new array containing the CSV header names
     */
    @Override
    public String[] headers() {
        return new String[] {"id", "role", "fullName", "email", "passwordHash"};
    }

    /**
     * Creates a pharmacist or administrator from a CSV row.
     *
     * @param row the CSV values keyed by column name
     * @return the corresponding user object
     * @throws RuntimeException if the row is malformed or a value violates the user rules
     */
    @Override
    public User fromRow(Map<String, String> row) {
        int id = Integer.parseInt(requiredValue(row, "id").trim());
        String roleText = requiredValue(row, "role").trim();
        String fullName = requiredValue(row, "fullName");
        String email = requiredValue(row, "email");
        String passwordHash = requiredValue(row, "passwordHash");

        if (roleText.equalsIgnoreCase(Role.PHARMACIST.name())
                || roleText.equalsIgnoreCase(Role.PHARMACIST.label())) {
            return new Pharmacist(id, fullName, email, passwordHash);
        }
        if (roleText.equalsIgnoreCase(Role.ADMINISTRATOR.name())
                || roleText.equalsIgnoreCase(Role.ADMINISTRATOR.label())) {
            return new Administrator(id, fullName, email, passwordHash);
        }
        throw new IllegalArgumentException("Unknown user role: " + roleText);
    }

    /**
     * Converts a user into a row containing every user CSV column.
     *
     * @param user the user to convert
     * @return the user's values keyed by column name
     */
    @Override
    public Map<String, String> toRow(User user) {
        Map<String, String> row = new HashMap<>();
        row.put("id", Integer.toString(user.getId()));
        row.put("role", user.role().name());
        row.put("fullName", user.getFullName());
        row.put("email", user.getEmail());
        row.put("passwordHash", user.getPasswordHash());
        return row;
    }

    /**
     * Finds a user by id.
     *
     * @param id the user id
     * @return the user, or null if there is none with that id
     */
    @Override
    public User findById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    /**
     * Finds a user by email without regard to letter case.
     *
     * @param email the email address to look for
     * @return the user, or null if there is none with that email
     */
    @Override
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Returns a defensive copy of all loaded users.
     *
     * @return a new list containing all users
     */
    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    /**
     * Inserts a user or replaces the user with the same id, then saves the CSV.
     *
     * @param user the user to insert or update
     * @throws IllegalArgumentException if user is null
     * @throws DataStorageException if the file cannot be written
     */
    @Override
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }

        List<User> updatedUsers = new ArrayList<>(users);
        int existingIndex = indexOfId(updatedUsers, user.getId());
        if (existingIndex < 0) {
            updatedUsers.add(user);
        } else {
            updatedUsers.set(existingIndex, user);
        }

        writeUsers(updatedUsers);
        users.clear();
        users.addAll(updatedUsers);
    }

    /**
     * Returns one greater than the largest loaded id, or 1 if no users exist.
     *
     * @return the next user id
     */
    @Override
    public int nextId() {
        int largestId = 0;
        for (User user : users) {
            if (user.getId() > largestId) {
                largestId = user.getId();
            }
        }
        return largestId + 1;
    }

    private String requiredValue(Map<String, String> row, String columnName) {
        String value = row.get(columnName);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing value for " + columnName + ".");
        }
        return value;
    }

    private int indexOfId(List<User> usersToSearch, int id) {
        for (int i = 0; i < usersToSearch.size(); i++) {
            if (usersToSearch.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    private void writeUsers(List<User> usersToWrite) {
        List<Map<String, String>> rows = new ArrayList<>();
        for (User user : usersToWrite) {
            rows.add(toRow(user));
        }
        try {
            csvFile.write(path, headers(), rows);
        } catch (IOException e) {
            throw new DataStorageException("Could not write user data to " + path + ".", e);
        }
    }
}
