package com.testmu.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * TestDataLoader: reads test data from JSON, YAML, and CSV.
 * All files live under src/test/resources/testdata/.
 */
public class TestDataLoader {

    private static final Logger logger = LogManager.getLogger(TestDataLoader.class);
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    private static final String DATA_DIR = "testdata/";

    private TestDataLoader() {}

    // ─── JSON ────────────────────────────────────────────────────

    public static <T> T loadJson(String filename, Class<T> clazz) {
        try (InputStream is = getResourceStream(DATA_DIR + filename)) {
            T data = JSON_MAPPER.readValue(is, clazz);
            logger.info("Loaded JSON: {}", filename);
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load JSON file: " + filename, e);
        }
    }

    public static List<Map<String, Object>> loadJsonList(String filename) {
        try (InputStream is = getResourceStream(DATA_DIR + filename)) {
            List<Map<String, Object>> data = JSON_MAPPER.readValue(is,
                JSON_MAPPER.getTypeFactory().constructCollectionType(List.class, Map.class));
            logger.info("Loaded JSON list from: {}", filename);
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load JSON list: " + filename, e);
        }
    }

    // ─── YAML ────────────────────────────────────────────────────

    public static <T> T loadYaml(String filename, Class<T> clazz) {
        try (InputStream is = getResourceStream(DATA_DIR + filename)) {
            T data = YAML_MAPPER.readValue(is, clazz);
            logger.info("Loaded YAML: {}", filename);
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load YAML file: " + filename, e);
        }
    }

    // ─── CSV ─────────────────────────────────────────────────────

    public static List<Map<String, String>> loadCsv(String filename) {
        try (InputStream is = getResourceStream(DATA_DIR + filename)) {
            CsvMapper csvMapper = new CsvMapper();
            CsvSchema schema = CsvSchema.emptySchema().withHeader();
            List<Map<String, String>> data = csvMapper
                .readerFor(Map.class)
                .with(schema)
                .<Map<String, String>>readValues(is)
                .readAll();
            logger.info("Loaded CSV: {} ({} rows)", filename, data.size());
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load CSV file: " + filename, e);
        }
    }

    /**
     * Convert CSV to TestNG DataProvider format: Object[][]
     */
    public static Object[][] csvToDataProvider(String filename) {
        List<Map<String, String>> rows = loadCsv(filename);
        Object[][] data = new Object[rows.size()][1];
        for (int i = 0; i < rows.size(); i++) {
            data[i][0] = rows.get(i);
        }
        return data;
    }

    /**
     * Convert JSON list to TestNG DataProvider format: Object[][]
     */
    public static Object[][] jsonListToDataProvider(String filename) {
        List<Map<String, Object>> list = loadJsonList(filename);
        Object[][] data = new Object[list.size()][1];
        for (int i = 0; i < list.size(); i++) {
            data[i][0] = list.get(i);
        }
        return data;
    }

    // ─── Private Helpers ─────────────────────────────────────────

    private static InputStream getResourceStream(String path) {
        InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream(path);
        if (is == null) throw new RuntimeException("Resource not found: " + path);
        return is;
    }
}
