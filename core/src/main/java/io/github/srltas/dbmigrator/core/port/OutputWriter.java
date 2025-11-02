package io.github.srltas.dbmigrator.core.port;

import java.util.List;

/**
 * 변환된 DDL 스크립트를 최종 목적지에 출력하는 기능 명세(Port)
 */
@FunctionalInterface
public interface OutputWriter {
    /**
     * 변환된 DDL 스크립트 리스트를 최종 목적지에 출력합니다.
     * (예: 파일에 쓰기, DB에 직접 실행하기)
     * @param fileName 출력할 파일 이름
     * @param ddlScripts DDL 명령어 리스트
     */
    void write(String fileName, List<String> ddlScripts);
}
