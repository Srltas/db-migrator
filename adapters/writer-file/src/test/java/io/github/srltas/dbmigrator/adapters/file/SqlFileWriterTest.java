package io.github.srltas.dbmigrator.adapters.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("SqlFileWriter 테스트")
class SqlFileWriterTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("주어진 DDL 스크립트 리스트를 파일에 정확히 써야 한다")
    void shouldWriteDdlScriptsToFileCorrectly() throws IOException {
        // given: 테스트할 파일 경로와 DDL 스크립트 리스트 준비
        String tempFileName = "output.sql";
        Path outputFile = tempDir.resolve(tempFileName);
        SqlFileWriter writer = new SqlFileWriter(tempDir);

        List<String> ddlScripts = List.of(
            "CREATE TABLE \"EMP\" ( ... );",
            "CREATE TABLE \"DEPT\" ( ... );"
        );

        // when: 파일 쓰기 메소드 실행
        writer.write(tempFileName, ddlScripts);

        // then: 파일이 실제로 생성되었고, 내용이 정확한지 검증
        assertTrue(Files.exists(outputFile), "출력 파일이 생성되어야 합니다.");

        String fileContent = Files.readString(outputFile);
        String expectedContent = "CREATE TABLE \"EMP\" ( ... );\n\nCREATE TABLE \"DEPT\" ( ... );";

        assertEquals(expectedContent, fileContent, "파일의 내용이 예상과 일치해야 합니다.");
    }

    @Test
    @DisplayName("빈 스크립트 리스트를 받았을 때 빈 파일을 생성해야 한다")
    void shouldCreateEmptyFileForEmptyScriptList() throws IOException {
        // given
        String tempFileName = "empty_output.sql";
        Path outputFile = tempDir.resolve(tempFileName);
        SqlFileWriter writer = new SqlFileWriter(tempDir);
        List<String> emptyScripts = Collections.emptyList();

        // when
        writer.write(tempFileName, emptyScripts);

        // then
        assertTrue(Files.exists(outputFile));
        String fileContent = Files.readString(outputFile);
        assertTrue(fileContent.isEmpty(), "파일의 내용은 비어있어야 합니다.");
    }
}