package io.github.srltas.dbmigrator.adapters.oracle;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

import io.github.srltas.dbmigrator.core.model.DatabaseSchema;
import io.github.srltas.dbmigrator.core.model.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Mockito를 사용하여 실제 DB 연결 없이 OracleSchemaReader의 로직을 테스트
 */
@ExtendWith(MockitoExtension.class)
class OracleSchemaReaderTest {
    private final DbConfig testDbConfig = new DbConfig("jdbc:oracle:thin:@localhost:1521:XE", "testuser", "testpass", java.util.List.of("TEST_OWNER"));

    private OracleSchemaReader schemaReader;

    @Mock private Connection mockConnection;
    @Mock private PreparedStatement mockTableStmt;
    @Mock private PreparedStatement mockViewStmt;
    @Mock private PreparedStatement mockColumnStmt;
    @Mock private PreparedStatement mockPkStmt;
    @Mock private ResultSet mockTableRs;
    @Mock private ResultSet mockViewRs;
    @Mock private ResultSet mockColumnRs;
    @Mock private ResultSet mockPkRs;

    @BeforeEach
    void setUp() throws SQLException {
        MockedStatic<DriverManager> mockedDriverManager = mockStatic(DriverManager.class);
        mockedDriverManager.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
            .thenReturn(mockConnection);

        when(mockConnection.prepareStatement(contains("ALL_TABLES"))).thenReturn(mockTableStmt);
        when(mockConnection.prepareStatement(contains("ALL_VIEWS"))).thenReturn(mockViewStmt);
        when(mockConnection.prepareStatement(contains("ALL_TAB_COLUMNS"))).thenReturn(mockColumnStmt);
        when(mockConnection.prepareStatement(contains("ALL_CONSTRAINTS"))).thenReturn(mockPkStmt);

        when(mockTableStmt.executeQuery()).thenReturn(mockTableRs);
        when(mockViewStmt.executeQuery()).thenReturn(mockViewRs);
        when(mockColumnStmt.executeQuery()).thenReturn(mockColumnRs);
        when(mockPkStmt.executeQuery()).thenReturn(mockPkRs);

        schemaReader = new OracleSchemaReader(testDbConfig);
    }

    @Test
    @DisplayName("스키마를 읽었을 떄 테이블과 컬럼 정보가 올바르게 파싱되어야 한다")
    void readSchema_ShouldParseTableAndColumnsCorrectly() throws SQLException {
        // given: 가짜 ResultSet이 반환할 데이터 정의
        when(mockTableRs.next()).thenReturn(true, false);
        when(mockTableRs.getString("TABLE_NAME")).thenReturn("TEST_TABLE");

        when(mockViewRs.next()).thenReturn(true, false);
        when(mockViewRs.getString("VIEW_NAME")).thenReturn("TEST_VIEW");

        when(mockColumnRs.next()).thenReturn(true, true, false);
        when(mockColumnRs.getString("COLUMN_NAME")).thenReturn("TEST_PK", "TEST_COL");
        when(mockColumnRs.getString("DATA_TYPE")).thenReturn("NUMBER", "VARCHAR2");
        when(mockColumnRs.getInt("DATA_LENGTH")).thenReturn(22, 10);
        when(mockColumnRs.getInt("DATA_PRECISION")).thenReturn(4, 0);
        when(mockColumnRs.getInt("DATA_SCALE")).thenReturn(0, 0);
        when(mockColumnRs.getString("NULLABLE")).thenReturn("N", "Y");
        when(mockColumnRs.getString("DATA_DEFAULT")).thenReturn(null);

        when(mockPkRs.next()).thenReturn(true, false);
        when(mockPkRs.getString("COLUMN_NAME")).thenReturn("TEST_PK");

        // when: 테스트 대상 메소드 실행
        DatabaseSchema resultSchema = schemaReader.readSchema();

        // then: 결과 검증
        assertNotNull(resultSchema);
        assertEquals(1, resultSchema.getTables().size());
        assertEquals(1, resultSchema.getViews().size());

        var resultTable = resultSchema.getTables().getFirst();
        assertEquals("TEST_TABLE", resultTable.getName());
        assertEquals(2, resultTable.getColumns().size());

        var resultView = resultSchema.getViews().getFirst();
        assertEquals("TEST_VIEW", resultView.getName());

        var dataColumn = resultTable.getColumns().getLast();
        assertEquals("TEST_COL", dataColumn.getName());
        assertFalse(dataColumn.isPrimaryKey());
        assertTrue(dataColumn.isNullable());

        var primaryColumn = resultTable.getColumns().getFirst();
        assertEquals("TEST_PK", primaryColumn.getName());
        assertTrue(primaryColumn.isPrimaryKey());
        assertFalse(primaryColumn.isNullable());

        // verify: 특정 메소드가 정확히 호출되었는지 검증
        verify(mockTableStmt, times(1)).setString(1, "TEST_OWNER");
    }
}