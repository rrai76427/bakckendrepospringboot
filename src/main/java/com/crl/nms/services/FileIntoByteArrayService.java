package com.crl.nms.services;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 *
 * @author Sneha Prajapati
 */

@Service
@Transactional
public class FileIntoByteArrayService {

    public void uploadFile(String inputFilePath, String outputFilePath) {

        Thread.ofPlatform().start(()->{
            byte[] buffer = new byte[1024 * 1024];

            try (var inputFile = Files.newInputStream(Path.of(inputFilePath));
                 var outputFile = Files.newOutputStream(Path.of(outputFilePath))) {
                int byteRead;
                while ((byteRead = inputFile.read(buffer)) != -1) {
                    outputFile.write(buffer, 0, byteRead);
                    Arrays.fill(buffer,(byte)0);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
