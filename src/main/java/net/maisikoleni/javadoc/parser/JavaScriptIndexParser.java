package net.maisikoleni.javadoc.parser;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

public final class JavaScriptIndexParser {

	private static final Pattern JSON_ENTITY_ARRAY_PATTERN = Pattern
			.compile("^\\w++\\s*+=\\s*+([^;]++)(;\\s*+\\w++\\(\\)\\s*+;)?\\s*+$");

	// JDK 25+ index entries include a `k` display-kind field that the JDK does not use for ranking.
	private static final JsonMapper MAPPER = JsonMapper.builder()
			.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private JavaScriptIndexParser() {
	}

	static <T extends JsonSearchableEntity> List<T> parseJavaScriptIndex(String content, Class<T> entityType) {
		/*
		 * If possible, deal with the fact that the index files are JavaScript and not
		 * JSON by extracting the JSON array in the assignment.
		 */
		Matcher matcher = JSON_ENTITY_ARRAY_PATTERN.matcher(content);
		String jsonEntityArray = matcher.matches() ? matcher.group(1) : content;
		try {
			return MAPPER.readValue(jsonEntityArray,
					MAPPER.getTypeFactory().constructParametricType(List.class, entityType));
		} catch (JacksonException e) {
			throw new IllegalArgumentException("invalid javadoc search index content", e);
		}
	}

	public static JsonJavadocIndex parseJavaScriptIndexes(String moduleSearchIndex, String packageSearchIndex,
			String typeSearchIndex, String memberSearchIndex, String tagSearchIndex) {
		return new JsonJavadocIndex(parseJavaScriptIndex(moduleSearchIndex, JsonModule.class),
				parseJavaScriptIndex(packageSearchIndex, JsonPackage.class),
				parseJavaScriptIndex(typeSearchIndex, JsonType.class),
				parseJavaScriptIndex(memberSearchIndex, JsonMember.class),
				parseJavaScriptIndex(tagSearchIndex, JsonTag.class));
	}
}
