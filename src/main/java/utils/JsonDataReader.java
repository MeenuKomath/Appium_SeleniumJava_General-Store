package utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class JsonDataReader {

    public static Object[][] getTestData(String jsonFilePath, String sectionKey) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, List<Map<String, Object>>> rootData = mapper.readValue(
                new File(jsonFilePath),
                new TypeReference<Map<String, List<Map<String, Object>>>>() {}
        );

        List<Map<String, Object>> testList = rootData.get(sectionKey);
        Object[][] data = new Object[testList.size()][1];
        for (int i = 0; i < testList.size(); i++) {
            data[i][0] = testList.get(i);
        }
        return data;
    }
}
