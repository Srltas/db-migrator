package io.github.srltas.dbmigrator.core.port;

import java.util.List;

import io.github.srltas.dbmigrator.core.model.DatabaseSchema;

/**
 * 중간 표준 모델을 특정 DBMS 문법으로 변환하는 기능 명세(Port)
 */
public interface SyntaxConverter {
    /**
     * 중간 표준 테이블을 타겟 DBMS의 문법에 맞는 DDL 스크립트로 변환합니다.
     * @param schema 중간 표준 모델 객체
     * @return DDL 명령어 리스트 (예: "CREATE TABLE ...")
     */
    List<String> convertTable(DatabaseSchema schema);

    /**
     * 중간 표준 뷰를 타겟 DBMS의 문법에 맞는 DDL 스크립트로 변환합니다.
     * @param schema 중간 표준 모델 객체
     * @return DDL 명령어 리스트 (예: "CREATE VIEW ...")
     */
    List<String> convertView(DatabaseSchema schema);
}
