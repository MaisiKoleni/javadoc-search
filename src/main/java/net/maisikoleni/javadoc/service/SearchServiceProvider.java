package net.maisikoleni.javadoc.service;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.util.Objects;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Default;
import jakarta.enterprise.inject.spi.InjectionPoint;
import jakarta.enterprise.util.Nonbinding;
import jakarta.inject.Inject;
import jakarta.inject.Qualifier;
import jakarta.inject.Singleton;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.Produces;

import org.jboss.resteasy.reactive.server.core.CurrentRequestManager;

import net.maisikoleni.javadoc.Constants;

@Singleton
public class SearchServiceProvider {

	private final JavadocSearchEngines javadocSearchEngines;

	@Inject
	SearchServiceProvider(JavadocSearchEngines javadocSearchEngines) {
		this.javadocSearchEngines = javadocSearchEngines;
	}

	@Produces
	@Default
	@RequestScoped
	public SearchService newRequestDependent() {
		var request = CurrentRequestManager.get();
		if (request == null)
			throw new InternalServerErrorException("No current REST request found.");
		var id = request.getPathParameter(Constants.LIBRARY_ID_PARAMETER, false);
		if (id == null)
			throw new InternalServerErrorException(
					"No path parameter with name '" + Constants.LIBRARY_ID_PARAMETER + "' found.");
		return new SearchService(javadocSearchEngines, id);
	}

	@Produces
	@FixLibraryId("")
	public SearchService newTargetDependent(InjectionPoint injectionPoint) {
		var annotation = injectionPoint.getAnnotated().getAnnotation(FixLibraryId.class);
		Objects.requireNonNull(annotation, "Target dependent SearchService must be qualified with FixLibraryId");
		var id = annotation.value();
		if (FixLibraryId.DEFAULT.equals(id))
			id = javadocSearchEngines.getDefaultLibraryId();
		return new SearchService(javadocSearchEngines, id);
	}

	@Qualifier
	@Retention(RUNTIME)
	@Documented
	public @interface FixLibraryId {

		String DEFAULT = "";

		@Nonbinding
		String value() default DEFAULT;
	}
}
