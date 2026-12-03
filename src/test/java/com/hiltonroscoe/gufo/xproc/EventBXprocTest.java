package com.hiltonroscoe.gufo.xproc;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A step run delivers an information set. An empty for-each produces an empty
 * sequence. A dynamic error outside a try fails the pipeline. p:error raises a
 * step error. A try discards the failed subpipeline's output. Identity copies,
 * sink discards, a static error stops evaluation, and a readable resource loads
 * an information set. Concatenation and the readable-port union are recorded
 * because the checker rejects the union sign.
 */
class EventBXprocTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String PREFIX = "xproc:EventB-";
    private static final Pattern CLAUSE = Pattern.compile("(?:cov|ebcov):clauseNumber \"([^\"]+)\"");
    private static final Pattern STATUS = Pattern.compile("ebcov:status \"([^\"]+)\"");
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");
    private static final Pattern PREFIX_SENTENCE = Pattern.compile(
            "event: .+; carrier: .+; class: .+; claim: .+\\..*");

    private static final List<String> DEVELOPMENTS = List.of(
            "step-run",
            "for-each-empty",
            "step-failure",
            "error-raise",
            "try-abandon",
            "identity-copy",
            "sink-discard",
            "static-stop",
            "document-load");

    private static Map<String, Path> generated;

    @BeforeAll
    static void translate() throws Exception {
        generated = new java.util.LinkedHashMap<>();
        for (String name : DEVELOPMENTS) {
            generated.put(name, CamilleProject.generate(ROOT.resolve("eventb").resolve(name)));
        }
    }

    @Test
    void everyManifestLeafIsInAnEventBRegistry() throws Exception {
        Set<String> leaves = clauses(Files.readString(ROOT.resolve("ontology/coverage.ttl"), StandardCharsets.UTF_8));
        List<Path> registries = new ArrayList<>();
        registries.add(ROOT.resolve("eventb/obligations-coverage.ttl"));
        for (String name : DEVELOPMENTS) {
            registries.add(ROOT.resolve("eventb").resolve(name + "-coverage.ttl"));
        }
        Set<String> covered = new LinkedHashSet<>();
        for (Path registry : registries) {
            String text = Files.readString(registry, StandardCharsets.UTF_8);
            assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/eventb-coverage#>"),
                    registry.toString());
            assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xproc#"), registry.toString());
            covered.addAll(clauses(text));
            Matcher rationales = RATIONALE.matcher(text);
            while (rationales.find()) {
                assertTrue(PREFIX_SENTENCE.matcher(rationales.group(1)).matches(), rationales.group(1));
            }
        }
        String obligations = Files.readString(registries.get(0), StandardCharsets.UTF_8);
        Matcher statuses = STATUS.matcher(obligations);
        while (statuses.find()) {
            String status = statuses.group(1);
            assertTrue(status.equals("recorded") || status.equals("left-in-owl"), status);
        }
        Set<String> missing = new LinkedHashSet<>(leaves);
        missing.removeAll(covered);
        assertEquals(Set.of(), missing);
        EventBText.check(generated.get("step-run"), obligations, PREFIX);
        try (Stream<Path> files = Files.list(ROOT.resolve("ontology"))) {
            files.filter(path -> path.toString().endsWith(".ttl")).forEach(path -> {
                try {
                    String text = Files.readString(path, StandardCharsets.UTF_8);
                    assertFalse(text.contains("https://hiltonroscoe.com/ns/gufo/eventb-coverage#"),
                            path.toString());
                } catch (Exception ex) {
                    throw new AssertionError(path.toString(), ex);
                }
            });
        }
    }

    @Test
    void stepRunDeliversAnInformationSet() throws Exception {
        walk("step-run", "step-run-coverage.ttl", "StepRun_flag.bum",
                "xproc:EventB-run", "xproc:EventB-run-flag",
                "run", "run", "phase=delivered\u21d4outputReady=TRUE",
                "idle", false, "delivered", true);
        Map<String, EventSpec> concrete = events(generated.get("step-run").resolve("StepRun_flag.bum"));
        assertEquals("run", concrete.get("iterate").refines);
        assertEquals("run", concrete.get("recover").refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertTrue(enabled(concrete.get("iterate"), start));
        assertTrue(enabled(concrete.get("recover"), start));
        assertFalse(enabled(concrete.get("iterate"), apply(start, concrete.get("iterate").actions)));
        assertFalse(enabled(concrete.get("recover"), apply(start, concrete.get("recover").actions)));
    }

    @Test
    void emptyForEachProducesAnEmptySequence() throws Exception {
        walk("for-each-empty", "for-each-empty-coverage.ttl", "ForEachEmpty_flag.bum",
                "xproc:EventB-skip", "xproc:EventB-skip-flag",
                "skip", "skip", "phase=empty\u21d4emptyOutputs=TRUE",
                "pending", false, "empty", true);
    }

    @Test
    void dynamicErrorOutsideATryFailsThePipeline() throws Exception {
        walk("step-failure", "step-failure-coverage.ttl", "StepFailure_flag.bum",
                "xproc:EventB-fail", "xproc:EventB-fail-flag",
                "fail", "fail", "phase=failed\u21d4pipelineFailed=TRUE",
                "running", false, "failed", true);
    }

    @Test
    void errorStepRaisesAStepError() throws Exception {
        walk("error-raise", "error-raise-coverage.ttl", "ErrorRaise_flag.bum",
                "xproc:EventB-raise", "xproc:EventB-raise-flag",
                "raise", "raise", "phase=raised\u21d4errorRaised=TRUE",
                "running", false, "raised", true);
    }

    @Test
    void tryDiscardsTheFailedSubpipeline() throws Exception {
        walk("try-abandon", "try-abandon-coverage.ttl", "TryAbandon_flag.bum",
                "xproc:EventB-abandon", "xproc:EventB-abandon-flag",
                "abandon", "abandon", "phase=abandoned\u21d4outputAbandoned=TRUE",
                "running", false, "abandoned", true);
    }

    @Test
    void identityCopiesTheSourceInformationSet() throws Exception {
        walk("identity-copy", "identity-copy-coverage.ttl", "IdentityCopy_flag.bum",
                "xproc:EventB-copy", "xproc:EventB-copy-flag",
                "copy", "copy", "phase=copied\u21d4copiedFlag=TRUE",
                "pending", false, "copied", true);
        Map<String, EventSpec> concrete = events(generated.get("identity-copy").resolve("IdentityCopy_flag.bum"));
        assertTrue(concrete.get("copy").actions.contains("result \u2254 source"));
    }

    @Test
    void sinkDiscardsItsInput() throws Exception {
        walk("sink-discard", "sink-discard-coverage.ttl", "SinkDiscard_flag.bum",
                "xproc:EventB-sink", "xproc:EventB-sink-flag",
                "sink", "sink", "phase=sunk\u21d4sunkFlag=TRUE",
                "received", false, "sunk", true);
    }

    @Test
    void staticErrorStopsEvaluation() throws Exception {
        walk("static-stop", "static-stop-coverage.ttl", "StaticStop_flag.bum",
                "xproc:EventB-stop", "xproc:EventB-stop-flag",
                "stop", "stop", "phase=stopped\u21d4rejected=TRUE",
                "open", false, "stopped", true);
        Map<String, EventSpec> concrete = events(generated.get("static-stop").resolve("StaticStop_flag.bum"));
        assertEquals("stop", concrete.get("cycle").refines);
        assertEquals("stop", concrete.get("unconnected").refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertTrue(enabled(concrete.get("cycle"), start));
        assertTrue(enabled(concrete.get("unconnected"), start));
        assertFalse(enabled(concrete.get("cycle"), apply(start, concrete.get("cycle").actions)));
    }

    @Test
    void documentLoadYieldsAnInformationSet() throws Exception {
        walk("document-load", "document-load-coverage.ttl", "DocumentLoad_flag.bum",
                "xproc:EventB-load", "xproc:EventB-load-flag",
                "load", "load", "phase=loaded\u21d4documentLoaded=TRUE",
                "pending", false, "loaded", true);
        Map<String, EventSpec> concrete = events(generated.get("document-load").resolve("DocumentLoad_flag.bum"));
        assertEquals("load", concrete.get("data").refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertTrue(enabled(concrete.get("data"), start));
        State loaded = apply(start, concrete.get("data").actions);
        assertEquals(new State("loaded", true), loaded);
        assertFalse(enabled(concrete.get("data"), loaded));
    }

    @Test
    void checkerRejectsUnionDisjunctionAndCardinality() throws Exception {
        IllegalArgumentException union = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment("result \u2254 result \u222a iteration"));
        assertTrue(union.getMessage().contains("not Event-B text"), union.getMessage());
        IllegalArgumentException disjunction = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("phase=same\u2228phase=different"));
        assertTrue(disjunction.getMessage().contains("not Event-B text"), disjunction.getMessage());

        Path dir = Files.createTempDirectory("xproc-card");
        Files.writeString(dir.resolve("CardCtx.camille"), """
                context CardCtx
                sets
                  Docs
                constants
                  docs
                axioms
                  @docs docs∈Docs
                end
                """);
        Files.writeString(dir.resolve("CardCount.camille"), """
                machine CardCount
                sees CardCtx
                variables
                  n
                invariants
                  @typing_n n∈Docs
                events
                  event INITIALISATION
                  then
                  @init n ≔ docs
                  end
                  event count
                  where
                  @grd n=card(docs)
                  then
                  @act n ≔ docs
                  end
                end
                """);
        Path generatedCard = CamilleProject.generate(dir);
        IllegalArgumentException card = assertThrows(IllegalArgumentException.class,
                () -> EventBText.check(generatedCard, obligationsRegistry(), PREFIX));
        assertTrue(card.getMessage().contains("unknown operator card"), card.getMessage());
    }

    private static void walk(String development, String registryName, String concreteFile,
                             String abstractId, String concreteId, String event, String refines,
                             String glue, String beforePhase, boolean beforeFlag,
                             String afterPhase, boolean afterFlag) throws Exception {
        String registry = Files.readString(ROOT.resolve("eventb").resolve(registryName), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(generated.get(development), registry, PREFIX);
        assertTrue(ids.contains(abstractId), ids.toString());
        assertTrue(ids.contains(concreteId), ids.toString());
        Map<String, EventSpec> concrete = events(generated.get(development).resolve(concreteFile));
        assertEquals(glue, concrete.get("glue").predicate);
        assertEquals(refines, concrete.get(event).refines);
        State start = apply(new State(null, null), concrete.get("INITIALISATION").actions);
        assertEquals(new State(beforePhase, beforeFlag), start);
        assertTrue(enabled(concrete.get(event), start));
        State after = apply(start, concrete.get(event).actions);
        assertEquals(new State(afterPhase, afterFlag), after);
        assertFalse(enabled(concrete.get(event), after));
        assertTrue(after.phase.equals(afterPhase) == after.flag);
    }

    private static String obligationsRegistry() throws Exception {
        return Files.readString(ROOT.resolve("eventb/obligations-coverage.ttl"), StandardCharsets.UTF_8);
    }

    private static Set<String> clauses(String turtle) {
        Set<String> found = new LinkedHashSet<>();
        Matcher matcher = CLAUSE.matcher(turtle);
        while (matcher.find()) {
            found.add(matcher.group(1));
        }
        return found;
    }

    private static boolean enabled(EventSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208") || guard.endsWith("=TRUE") || guard.endsWith("=FALSE")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions) {
        State current = state;
        for (String action : actions) {
            current = assign(current, action);
        }
        return current;
    }

    private static State assign(State state, String action) {
        if (action.startsWith("phase \u2254 ")) {
            return new State(action.substring("phase \u2254 ".length()), state.flag);
        }
        if (action.startsWith("source \u2254 ") || action.startsWith("result \u2254 ")) {
            return state;
        }
        if (action.endsWith(" \u2254 FALSE")) {
            return new State(state.phase, false);
        }
        if (action.endsWith(" \u2254 TRUE")) {
            return new State(state.phase, true);
        }
        throw new AssertionError("unparsed action " + action);
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new java.util.LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")) {
            specs.put(name, new EventSpec(
                    element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec("", guards, actions, refines);
    }

    private record State(String phase, Boolean flag) {
    }

    private record EventSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
