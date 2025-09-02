package saf.integration.service;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class CsvService {
    
    public Path generateCsvFile(List<String[]> data, String fileName) throws IOException {
        Path path = Paths.get(fileName);
        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader("Column1", "Column2")
                .build();
        try (FileWriter out = new FileWriter(path.toFile());
             CSVPrinter printer = new CSVPrinter(out, csvFormat)) {
            for (String[] row : data) {
                printer.printRecord((Object[]) row);
            }
        }
        return path;
    }

}
