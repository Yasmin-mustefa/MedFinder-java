
package medfinder.repository.file;

import medfinder.exception.DataStorageException;
import medfinder.repository.LocalityRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FileLocalityRepository
        implements LocalityRepository, RowMapper<String[]> {

    private final Path filePath;
    private final List<String[]> localities;

    public FileLocalityRepository() {
        this(Paths.get("src/main/resources/seed/localities.csv"));
    }

    public FileLocalityRepository(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException(
                    "Locality CSV file path cannot be null.");
        }

        this.filePath = filePath;

        try {
            this.localities = mapAll(new CsvFile().read(filePath));
        } catch (IOException e) {
            throw new DataStorageException(
                    "Unable to read locality CSV file: " + filePath, e);
        }
    }

    @Override
    public String[] headers() {
        return new String[]{"region", "district"};
    }

    @Override
    public String[] fromRow(Map<String, String> row) {
        String region = row.get("region");
        String district = row.get("district");

        if (region == null || district == null
                || region.trim().isEmpty()
                || district.trim().isEmpty()) {
            throw new DataStorageException(
                    "Locality region and district cannot be empty.");
        }

        return new String[]{region.trim(), district.trim()};
    }

    @Override
    public Map<String, String> toRow(String[] locality) {
        if (locality == null || locality.length != 2) {
            throw new DataStorageException(
                    "A locality must contain a region and district.");
        }

        Map<String, String> row = new LinkedHashMap<>();
        row.put("region", locality[0]);
        row.put("district", locality[1]);
        return row;
    }

    @Override
    public List<String> findDistricts(String region) {
        List<String> districts = new ArrayList<>();

        if (region == null || region.trim().isEmpty()) {
            return districts;
        }

        for (String[] locality : localities) {
            if (locality[0].equalsIgnoreCase(region.trim())) {
                districts.add(locality[1]);
            }
        }

        return districts;
    }

    @Override
    public boolean exists(String region, String district) {
        if (region == null || district == null
                || region.trim().isEmpty()
                || district.trim().isEmpty()) {
            return false;
        }

        for (String[] locality : localities) {
            if (locality[0].equalsIgnoreCase(region.trim())
                    && locality[1].equalsIgnoreCase(district.trim())) {
                return true;
            }
        }

        return false;
    }
}
