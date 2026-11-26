package com.hiltonroscoe.gufo.xproc;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 2. The pipeline document, the step declaration, and a run of a step
 * are three individuals. A step has ports, options, and connections.
 * p:xslt binds a stylesheet on a port. Coverage is global.
 */
class PipelineGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xproc#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final Pattern ELEMENT_CLASS = Pattern.compile("xproc:\\w*Element\\s+a\\s+owl:Class");

    @Test
    void pipelinePassesTheGlobalGate() throws Exception {
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/pipeline.ttl"),
                ROOT.resolve("ontology/pipeline-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : List.of(
                    "https://hiltonroscoe.com/ns/gufo/xpath10#",
                    "https://hiltonroscoe.com/ns/gufo/xpath10#data-model",
                    "https://hiltonroscoe.com/ns/gufo/xpath31#",
                    "https://hiltonroscoe.com/ns/gufo/xslt#",
                    "https://hiltonroscoe.com/ns/gufo/xslt30#",
                    "https://hiltonroscoe.com/ns/gufo/xml#",
                    "https://hiltonroscoe.com/ns/gufo/xmlns#",
                    "https://hiltonroscoe.com/ns/gufo/xdm#",
                    "https://hiltonroscoe.com/ns/gufo/serialization#",
                    "https://hiltonroscoe.com/ns/gufo/xpath-functions#",
                    "https://hiltonroscoe.com/ns/gufo/uri#",
                    "https://hiltonroscoe.com/ns/gufo/citation#")) {
                assertFalse(text.contains("owl:imports <" + iri + ">"), file + " " + iri);
            }
            assertFalse(ELEMENT_CLASS.matcher(text).find(), file.toString());
            assertFalse(text.contains("rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xml#Element>"),
                    file.toString());
            assertFalse(text.contains("rdfs:subClassOf xml1:Element"), file.toString());
        }

        var cqs = CqCatalog.read(ROOT.resolve("cq/pipeline-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path infoset = sibling("gufo-infoset", "ontology/foundational.ttl");
        Path items = sibling("gufo-infoset", "ontology/information-items.ttl");
        Path xmlbase = sibling("gufo-xmlbase", "ontology/foundational.ttl");
        Path baseUri = sibling("gufo-xmlbase", "ontology/base-uri.ttl");
        for (Path required : List.of(markup, infoset, items, xmlbase, baseUri)) {
            assertTrue(Files.isRegularFile(required), "sibling ontology is required and was not found: " + required);
        }

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/infoset#", infoset),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/infoset#information-items", items),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/xmlbase#", xmlbase),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/xmlbase#base-uri", baseUri)),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
