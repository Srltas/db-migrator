package io.github.srltas.dbmigrator.app;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.github.srltas.dbmigrator.adapters.cubrid.CubridSyntaxConverter;
import io.github.srltas.dbmigrator.adapters.file.SqlFileWriter;
import io.github.srltas.dbmigrator.adapters.oracle.DbConfig;
import io.github.srltas.dbmigrator.adapters.oracle.OracleSchemaReader;
import io.github.srltas.dbmigrator.app.config.AppConfig;
import io.github.srltas.dbmigrator.core.model.DatabaseSchema;
import io.github.srltas.dbmigrator.core.port.OutputWriter;
import io.github.srltas.dbmigrator.core.port.SchemaReader;
import io.github.srltas.dbmigrator.core.port.SyntaxConverter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MigratorApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(MigratorApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("마이그레이션 도구를 시작합니다.");

        if (args.length == 0 || !args[0].startsWith("--config=")) {
            System.err.println("오류: 설정 파일 경로를 지정해야 합니다. 예: --config=C:/config/migration.yml");
            return;
        }

        String configFilePath = args[0].substring("--config=".length());
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        mapper.findAndRegisterModules();

        AppConfig config;
        try (InputStream inputStream = new FileInputStream(configFilePath)) {
            config = mapper.readValue(inputStream, AppConfig.class);
        }

        SchemaReader reader = createReader(config);
        SyntaxConverter converter = createConverter(config);
        OutputWriter writer = createWriter(config);

        System.out.println("스키마를 읽는 중입니다...");
        DatabaseSchema schema = reader.readSchema();

        System.out.println("[Table] DDL을 변환하는 중입니다...");
        List<String> tableDdlScripts = converter.convertTable(schema);

        System.out.println("[VIEW] DDL을 변환하는 중입니다...");
        List<String> viewDdlScripts = converter.convertView(schema);

        System.out.println("[TABLE]을(를) 파일에 쓰는 중입니다...");
        writer.write("Table", tableDdlScripts);

        System.out.println("[VIEW]을(를) 파일에 쓰는 중입니다...");
        writer.write("View", viewDdlScripts);

        System.out.println("마이그레이션 작업이 성공적으로 완료되었습니다.");
    }

    private SchemaReader createReader(AppConfig config) {
        if ("ORACLE".equalsIgnoreCase(config.source().type())) {
            DbConfig dbConfig = new DbConfig(
                config.source().url(),
                config.source().user(),
                config.source().password(),
                config.source().schemas()
            );
            return new OracleSchemaReader(dbConfig);
        }
        throw new IllegalArgumentException("지원하지 않는 소스 타입입니다: " + config.source().type());
    }

    private SyntaxConverter createConverter(AppConfig config) {
        if ("CUBRID".equalsIgnoreCase(config.target().syntax())) {
            return new CubridSyntaxConverter();
        }
        throw new IllegalArgumentException("지원하지 않는 타겟 문법입니다: " + config.target().syntax());
    }

    private OutputWriter createWriter(AppConfig config) {
        if ("FILE".equalsIgnoreCase(config.target().outputMethod())) {
            Path baseDir = Path.of(System.getProperty("user.dir")).resolve(config.target().filePath());
            return new SqlFileWriter(baseDir);
        }
        throw new IllegalArgumentException("지원하지 않는 출력 방식입니다: " + config.target().outputMethod());
    }
}
