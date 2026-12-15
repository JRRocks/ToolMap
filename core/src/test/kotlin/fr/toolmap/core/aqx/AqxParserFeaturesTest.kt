package fr.toolmap.core.aqx

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.xml.SafeSax
import javax.xml.parsers.DocumentBuilder
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.parsers.ParserConfigurationException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The features of the DOM builder of [AqxParser]: those of SAX that keep it from fetching entities are asked of Xerces
 * only. On the JVM Xerces still gets them; a builder that knows no feature but namespaces and validation, as Android's,
 * is not asked for them, and nothing is logged at each read any more (essai du 2026-12-15, R3:
 * « aqx.parse.feature_general_entities » and « …_parameter_entities », 24 reads each).
 */
class AqxParserFeaturesTest {
    private val previousSink = Problems.sink
    private val problems = ArrayList<Problem>()

    @BeforeTest
    fun setUp() {
        Problems.sink = Problems.Sink { problems.add(it) }
    }

    @AfterTest
    fun tearDown() {
        Problems.sink = previousSink
    }

    @Test
    fun `on the JVM Xerces still gets the features of SAX`() {
        val factory = AqxParser.newDocumentBuilderFactory()
        assertTrue(SafeSax.isXerces(factory), factory.javaClass.name)
        assertFalse(factory.getFeature(GENERAL_ENTITIES))
        assertFalse(factory.getFeature(PARAMETER_ENTITIES))
        assertTrue(problems.isEmpty(), problems.joinToString { it.where })
    }

    @Test
    fun `a builder that knows only namespaces and validation is asked nothing else`() {
        val name =
            withFactory {
                val factory = AqxParser.newDocumentBuilderFactory()
                assertIs<DomOnlyBuilderFactory>(factory)
                assertFalse(SafeSax.isXerces(factory))
                AqxParser.parse("""<?xml version="1.0"?><aqx version="11"><name>Essai</name></aqx>""").file.name
            }
        assertEquals("Essai", name)
        assertTrue(problems.isEmpty(), problems.joinToString { it.where })
    }

    @Test
    fun `with such a builder DOCTYPEs and entities are still refused before the read`() {
        withFactory {
            assertFailsWith<AqxParseException> {
                AqxParser.parse(
                    """<?xml version="1.0"?><!DOCTYPE aqx [<!ENTITY x SYSTEM "file:///etc/passwd">]><aqx>&x;</aqx>""",
                )
            }
            assertFailsWith<AqxParseException> {
                AqxParser.parse("""<!DOCTYPE aqx SYSTEM "http://127.0.0.1:1/x.dtd"><aqx/>""")
            }
        }
    }

    private fun <T> withFactory(block: () -> T): T {
        val previous = System.getProperty(FACTORY_PROPERTY)
        System.setProperty(FACTORY_PROPERTY, DomOnlyBuilderFactory::class.java.name)
        try {
            return block()
        } finally {
            if (previous ==
                null
            ) {
                System.clearProperty(FACTORY_PROPERTY)
            } else {
                System.setProperty(FACTORY_PROPERTY, previous)
            }
        }
    }

    private companion object {
        const val FACTORY_PROPERTY = "javax.xml.parsers.DocumentBuilderFactory"
        const val GENERAL_ENTITIES = "http://xml.org/sax/features/external-general-entities"
        const val PARAMETER_ENTITIES = "http://xml.org/sax/features/external-parameter-entities"
    }
}

/**
 * A DOM builder factory that knows no feature but namespaces and validation, as Android's does (it refuses any other
 * with [ParserConfigurationException]); it reads with the JVM's own builder.
 */
class DomOnlyBuilderFactory : DocumentBuilderFactory() {
    private val inner: DocumentBuilderFactory = DocumentBuilderFactory.newDefaultInstance()

    override fun newDocumentBuilder(): DocumentBuilder {
        inner.isNamespaceAware = isNamespaceAware
        inner.isValidating = isValidating
        inner.isExpandEntityReferences = isExpandEntityReferences
        inner.isCoalescing = isCoalescing
        inner.isIgnoringComments = isIgnoringComments
        return inner.newDocumentBuilder()
    }

    override fun setAttribute(
        name: String,
        value: Any?,
    ): Unit = throw IllegalArgumentException(name)

    override fun getAttribute(name: String): Any = throw IllegalArgumentException(name)

    override fun setFeature(
        name: String,
        value: Boolean,
    ) {
        when (name) {
            NAMESPACES -> isNamespaceAware = value
            VALIDATION -> isValidating = value
            else -> throw ParserConfigurationException(name)
        }
    }

    override fun getFeature(name: String): Boolean =
        when (name) {
            NAMESPACES -> isNamespaceAware
            VALIDATION -> isValidating
            else -> throw ParserConfigurationException(name)
        }

    private companion object {
        const val NAMESPACES = "http://xml.org/sax/features/namespaces"
        const val VALIDATION = "http://xml.org/sax/features/validation"
    }
}
