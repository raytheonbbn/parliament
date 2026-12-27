package com.bbn.parliament.server.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.apache.jena.datatypes.xsd.XSDDatatype;
import org.apache.jena.rdf.model.Literal;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.ResourceFactory;
import org.apache.jena.vocabulary.RDFS;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

public class NTriplesUtilTest {
	private static Stream<Literal> literals() {
		return Stream.of(
			ResourceFactory.createStringLiteral("cat"),
			ResourceFactory.createStringLiteral("a \"quoted\" \\ string\n"),
			ResourceFactory.createStringLiteral("backspace \b and form feed \f"),
			ResourceFactory.createStringLiteral("caf\u00e9"),
			ResourceFactory.createLangLiteral("chat", "fr"),
			ResourceFactory.createTypedLiteral("5", XSDDatatype.XSDinteger),
			ResourceFactory.createTypedLiteral("2026-12-27", XSDDatatype.XSDdate));
	}

	/** The Explorer pages find a literal by parsing the string that they made from it. */
	@ParameterizedTest
	@MethodSource("literals")
	public void literalRoundTripFindsStatement(Literal literal) {
		Model model = ModelFactory.createDefaultModel();
		model.add(ResourceFactory.createResource("http://example.org/#s"), RDFS.label, literal);

		RDFNode parsed = NTriplesUtil.parseValue(NTriplesUtil.toNTriplesString(literal), model);

		assertEquals(literal, parsed);
		assertTrue(model.contains(null, null, parsed));
	}

	@Test
	public void languageLiteralKeepsItsLanguage() {
		assertEquals("\"chat\"@fr",
			NTriplesUtil.toNTriplesString(ResourceFactory.createLangLiteral("chat", "fr")));
	}

	@Test
	public void datatypeWithoutAngleBracketsIsAccepted() {
		Model model = ModelFactory.createDefaultModel();
		assertEquals(ResourceFactory.createTypedLiteral("5", XSDDatatype.XSDinteger),
			NTriplesUtil.parseLiteral("\"5\"^^" + XSDDatatype.XSDinteger.getURI(), model));
	}
}
