package com.gdit.applications.editrules.rules;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gdit.applications.editrules.rules.java.JavaRuleProvider;

/**
 * Selects the {@link RuleProvider} from {@code rules.source}.
 * Only {@code java} is implemented. A YAML/SpEL provider is a second
 * {@code @Bean} conditioned on {@code rules.source=yaml}.
 */
@Configuration(proxyBeanMethods = false)
public class RuleProviderConfiguration {

	@Bean
	@ConditionalOnProperty(name = "rules.source", havingValue = "java", matchIfMissing = true)
	JavaRuleProvider javaRuleProvider(List<EditRule> rules) {
		return new JavaRuleProvider(rules);
	}

}
