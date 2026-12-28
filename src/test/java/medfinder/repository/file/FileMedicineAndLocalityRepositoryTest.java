
package medfinder.repository.file;

import medfinder.model.Medicine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileMedicineAndLocalityRepositoryTest {

    @Test
    void shouldFindMedicineByIdFromSeedFile() {
        FileMedicineRepository repository =
                new FileMedicineRepository();

        Medicine medicine = repository.findById(1);

        assertNotNull(medicine);
        assertEquals("Paracetamol", medicine.getName());
    }

    @Test
    void shouldReturnElevenAddisAbabaSubCities() {
        FileLocalityRepository repository =
                new FileLocalityRepository();

        List<String> districts =
                repository.findDistricts("Addis Ababa");

        assertEquals(11, districts.size());
        assertTrue(districts.contains("Addis Ketema"));
        assertTrue(districts.contains("Akaky Kaliti"));
    }
}
