package io.github.srltas.dbmigrator.adapters.cubrid;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import io.github.srltas.dbmigrator.core.model.Column;
import io.github.srltas.dbmigrator.core.model.DatabaseSchema;
import io.github.srltas.dbmigrator.core.model.Table;
import io.github.srltas.dbmigrator.core.model.View;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CubridSyntaxConverter 테스트")
class CubridSyntaxConverterTest {

    private CubridSyntaxConverter converter;

    @BeforeEach
    void setUp() {
        converter = new CubridSyntaxConverter();
    }

    @Test
    @DisplayName("단일 테이블과 여러 컬럼에 대한 CREATE DDL을 올바르게 생성해야 한다")
    void shouldGenerateCorrectDdlForSingleTable() {
        // given: 테스트용 중간 표준 모델 객체 생성
        DatabaseSchema schema = getDatabaseSchema();

        // when: DDL 변환 실행
        List<String> tableDdlScripts = converter.convertTable(schema);

        // then: 결과 검증
        assertEquals(1, tableDdlScripts.size());
        String ddl = tableDdlScripts.getFirst();

        assertTrue(ddl.contains("CREATE TABLE \"EMP\""));
        assertTrue(ddl.contains("\"EMPNO\" NUMERIC(4) NOT NULL"));
        assertTrue(ddl.contains("\"ENAME\" VARCHAR(10) DEFAULT 'N/A' NOT NULL"));
        assertTrue(ddl.contains("\"HIREDATE\" DATETIME"));
        assertTrue(ddl.contains("CONSTRAINT \"pk_emp\" PRIMARY KEY (\"EMPNO\")"));
    }

    @Test
    @DisplayName("단일 뷰와 여러 컬럼에 대한 CREATE DDL을 올바르게 생성해야 한다")
    void shouldGenerateCorrectDdlForSingleView() {
        // given
        DatabaseSchema schema = getDatabaseSchema();

        // when
        List<String> viewDdlScript = converter.convertView(schema);

        // then
        assertEquals(1, viewDdlScript.size());
        String ddl = viewDdlScript.getFirst();

        assertTrue(ddl.contains("CREATE VIEW \"EMP_V\""));
        assertTrue(ddl.contains("\"EMPNO\" NUMERIC(4) NOT NULL"));
        assertTrue(ddl.contains("\"ENAME\" VARCHAR(10) DEFAULT 'N/A' NOT NULL"));
        assertTrue(ddl.contains("\"HIREDATE\" DATETIME"));
    }

    private static DatabaseSchema getDatabaseSchema() {
        DatabaseSchema dbSchema = new DatabaseSchema();
        var empNoCol = new Column("EMPNO", "NUMBER", 0, 4, 0, false, true, null);
        var eNameCol = new Column("ENAME", "VARCHAR", 10, 0, 0, false, false, "N/A");
        var hireDateCol = new Column("HIREDATE", "DATETIME", 0, 0, 0, true, false, null);
        var empTable = new Table("TEST_SCHEMA", "EMP", List.of(empNoCol, eNameCol, hireDateCol));
        var empView = new View("TEST_SCHEMA", "EMP_V", List.of(empNoCol, eNameCol, hireDateCol));
        dbSchema.addObjects(List.of(empTable));
        dbSchema.addObjects(List.of(empView));
        return dbSchema;
    }
}