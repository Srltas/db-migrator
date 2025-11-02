package io.github.srltas.dbmigrator.core.port;

import io.github.srltas.dbmigrator.core.model.DatabaseSchema;

/**
 * 소스 데이터베이스의 스키마를 읽는 기능 명세(Port)
 * 이 인터페이스를 구현하는 클래스를 특정 DBMS의 스키마를 읽어
 * 중간 표준 모델(DatabaseSchema)로 변환하는 책임일 가집니다.
 */
@FunctionalInterface
public interface SchemaReader {
    /**
     * 소스 데이터베이스의 스키마를 읽어 중간 표준 모델로 변환합니다.
     * @return 중간 표준 모델인 DatabaseSchema 객체
     */
    DatabaseSchema readSchema();
}
