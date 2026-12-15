package fr.toolmap.core.xml

import fr.toolmap.core.problem.Problem
import fr.toolmap.core.problem.Problems
import org.xml.sax.Attributes
import org.xml.sax.SAXNotRecognizedException
import org.xml.sax.helpers.DefaultHandler
import javax.xml.parsers.SAXParser
import javax.xml.parsers.SAXParserFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The features of the factory of [SafeSax]: Xerces's own feature, which keeps it from fetching the DTD a document names,
 * is asked of Xerces only. On the JVM Xerces still gets it; a parser that only knows the features of SAX, as Android's,
 * is not asked for it, and nothing is logged at each read any more (essai du 2026-12-15, « xml.sax.feature_external_dtd »).
 */
class SafeSaxTest {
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
    fun `on the JVM Xerces still gets its feature`() {
        val factory = SafeSax.factory()
        assertTrue(SafeSax.isXerces(factory), factory.javaClass.name)
        // Xerces fetches the DTD a document names unless told not to: the feature is set, to false.
        assertFalse(factory.getFeature(SafeSax.LOAD_EXTERNAL_DTD))
        assertFalse(factory.getFeature("http://xml.org/sax/features/external-general-entities"))
        assertFalse(factory.getFeature("http://xml.org/sax/features/external-parameter-entities"))
        assertTrue(problems.isEmpty(), problems.joinToString { it.where })
    }

    @Test
    fun `a parser that knows only the features of SAX is not asked for that of Xerces`() {
        val previous = System.getProperty(FACTORY_PROPERTY)
        System.setProperty(FACTORY_PROPERTY, SaxOnlyParserFactory::class.java.name)
        val root: String?
        try {
            val factory = SafeSax.factory()
            assertIs<SaxOnlyParserFactory>(factory)
            assertFalse(SafeSax.isXerces(factory))
            root = rootOf("""<?xml version="1.0"?><gpx version="1.1"><trk/></gpx>""")
        } finally {
            if (previous ==
                null
            ) {
                System.clearProperty(FACTORY_PROPERTY)
            } else {
                System.setProperty(FACTORY_PROPERTY, previous)
            }
        }
        assertEquals("gpx", root)
        assertTrue(problems.isEmpty(), problems.joinToString { it.where })
    }

    @Test
    fun `the other guards still refuse what the feature of Xerces would have stopped`() {
        val previous = System.getProperty(FACTORY_PROPERTY)
        System.setProperty(FACTORY_PROPERTY, SaxOnlyParserFactory::class.java.name)
        try {
            // A DOCTYPE that names a DTD is blanked before the read: nothing is fetched, the document is read.
            assertEquals(
                "gpx",
                rootOf("""<?xml version="1.0"?><!DOCTYPE gpx SYSTEM "http://127.0.0.1:1/never.dtd"><gpx/>"""),
            )
            // An entity declaration is refused.
            assertFailsWith<XmlReadException> {
                rootOf("""<?xml version="1.0"?><!DOCTYPE x [<!ENTITY e SYSTEM "file:///etc/passwd">]><gpx>&e;</gpx>""")
            }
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

    private fun rootOf(xml: String): String? {
        var root: String? = null
        SafeSax.parse(
            xml.toByteArray(),
            object : DefaultHandler() {
                override fun startElement(
                    uri: String?,
                    localName: String?,
                    qName: String?,
                    attributes: Attributes?,
                ) {
                    if (root == null) root = localName
                }
            },
        )
        return root
    }

    private companion object {
        const val FACTORY_PROPERTY = "javax.xml.parsers.SAXParserFactory"
    }
}

/**
 * A factory that knows only the features of SAX, as Android's does (it refuses any other with
 * [SAXNotRecognizedException]); it reads with the JVM's own parser.
 */
class SaxOnlyParserFactory : SAXParserFactory() {
    private val inner: SAXParserFactory = SAXParserFactory.newDefaultInstance()

    override fun newSAXParser(): SAXParser {
        inner.isNamespaceAware = isNamespaceAware
        return inner.newSAXParser()
    }

    override fun setFeature(
        name: String,
        value: Boolean,
    ) {
        if (!name.startsWith(SAX_FEATURES)) throw SAXNotRecognizedException(name)
        inner.setFeature(name, value)
    }

    override fun getFeature(name: String): Boolean {
        if (!name.startsWith(SAX_FEATURES)) throw SAXNotRecognizedException(name)
        return inner.getFeature(name)
    }

    private companion object {
        const val SAX_FEATURES = "http://xml.org/sax/features/"
    }
}
