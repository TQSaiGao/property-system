package me.tq.property_system.config

import javax.sql.DataSource
import org.jooq.DSLContext
import org.jooq.SQLDialect
import org.jooq.impl.DataSourceConnectionProvider
import org.jooq.impl.DefaultConfiguration
import org.jooq.impl.DefaultDSLContext
import org.jooq.impl.DefaultExecuteListenerProvider
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy

@Configuration
class JooqConfig {

    @Bean
    fun connectionProvider(dataSource: DataSource): DataSourceConnectionProvider {
        return DataSourceConnectionProvider(TransactionAwareDataSourceProxy(dataSource))
    }

    @Bean
    fun dslContext(connectionProvider: DataSourceConnectionProvider): DSLContext {
        val configuration = DefaultConfiguration()
        configuration.set(connectionProvider)
        configuration.set(SQLDialect.POSTGRES)

        // add log listener
        configuration.set(DefaultExecuteListenerProvider(JooqExecuteListener()))

        return DefaultDSLContext(configuration)
    }
}
