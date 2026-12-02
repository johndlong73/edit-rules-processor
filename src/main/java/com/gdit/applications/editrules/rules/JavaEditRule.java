package com.gdit.applications.editrules.rules;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

/**
 * Marks a Java {@link EditRule} that is active when {@code rules.source} is {@code java}.
 * A future YAML/SpEL provider can ignore these beans by selecting another source.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@ConditionalOnProperty(name = "rules.source", havingValue = "java", matchIfMissing = true)
public @interface JavaEditRule {

	@AliasFor(annotation = Component.class)
	String value() default "";

}
