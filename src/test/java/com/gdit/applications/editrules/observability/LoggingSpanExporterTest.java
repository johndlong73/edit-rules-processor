package com.gdit.applications.editrules.observability;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.sdk.trace.data.SpanData;

class LoggingSpanExporterTest {

	private final LoggingSpanExporter exporter = new LoggingSpanExporter();

	@Test
	void logsAChildSpanAndARootSpan() {
		SpanData child = span("E001", SpanContext.create(
				"0123456789abcdef0123456789abcdef",
				"fedcba9876543210",
				TraceFlags.getSampled(),
				TraceState.getDefault()));
		SpanData root = span("POST /validate", SpanContext.getInvalid());
		assertTrue(exporter.export(List.of(child, root)).isSuccess());
	}

	@Test
	void exportsAnEmptyBatchAndSupportsLifecycle() {
		assertTrue(exporter.export(List.of()).isSuccess());
		assertTrue(exporter.flush().isSuccess());
		assertTrue(exporter.shutdown().isSuccess());
	}

	private static SpanData span(String name, SpanContext parent) {
		SpanData span = mock(SpanData.class);
		when(span.getName()).thenReturn(name);
		when(span.getTraceId()).thenReturn("0123456789abcdef0123456789abcdef");
		when(span.getSpanId()).thenReturn("0123456789abcdef");
		when(span.getParentSpanContext()).thenReturn(parent);
		return span;
	}

}
