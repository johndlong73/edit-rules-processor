package com.gdit.applications.editrules.observability;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SpanExporter;

@Component
public class LoggingSpanExporter implements SpanExporter {

	private static final Logger log = LoggerFactory.getLogger(LoggingSpanExporter.class);

	@Override
	public CompletableResultCode export(Collection<SpanData> spans) {
		for (SpanData span : spans) {
			String parent = span.getParentSpanContext().isValid() ? span.getParentSpanId() : "none";
			log.info("span name={} traceId={} spanId={} parent={}", span.getName(), span.getTraceId(), span.getSpanId(), parent);
		}
		return CompletableResultCode.ofSuccess();
	}

	@Override
	public CompletableResultCode flush() {
		return CompletableResultCode.ofSuccess();
	}

	@Override
	public CompletableResultCode shutdown() {
		return CompletableResultCode.ofSuccess();
	}

}
