package io.github.srltas.dbmigrator.adapters.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import io.github.srltas.dbmigrator.core.port.OutputWriter;

/**
 * 변환된 DDL 스크립트를 로컬 파일에 쓰는 OutputWriter의 구현체
 */
public class SqlFileWriter implements OutputWriter {

    private final Path outputPath;

    /**
     * @param filePath 출력할 파일의 전체 경로 (예: "C:/temp/output.sql")
     */
    public SqlFileWriter(Path filePath) {
        this.outputPath = filePath;
    }

    @Override
    public void write(String fileName, List<String> ddlScripts) {
        String content = String.join("\n\n", ddlScripts);

        try {
            if (!Files.exists(outputPath)) {
                Files.createDirectories(outputPath);
            }

            Path filePath = outputPath.resolve(fileName);
            Files.writeString(filePath, content);

            System.out.println("DDL 스크립트가 성공적으로 파일에 저장되었습니다: " + outputPath.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("파일에 DDL 스크립트를 쓰는 중 오류 발생", e);
        }
    }
}
