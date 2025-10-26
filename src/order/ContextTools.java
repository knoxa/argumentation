package order;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.TransformerConfigurationException;

import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.AttributesImpl;

import xslt.Pipeline;
import xslt.PipelineBuilder;

public class ContextTools {

	/*
	 * In Formal Concept Analysis, a Context is a triple (G,M,I), where G (objects) and M (attributes) are sets and I is a subset of G X M.
	 * Here, objects and attributes are strings. The Context is represented by a map where the key is the object, and the values are attributes.
	 */
	
	public static void serializeContext(Map<String, Set<String>> context, Map<String, Set<String>> contextText, File file) throws SAXException, TransformerConfigurationException, FileNotFoundException {
		
		Pipeline pipeline = PipelineBuilder.getEmptyPipeline();
		pipeline.setOutput(new FileOutputStream(file));
		ContentHandler ch = pipeline.getContentHandler();
		
		serializeContext(context, contextText, ch);
	}

	
	public static void serializeContext(Map<String, Set<String>> context, Map<String, Set<String>> contextText, ContentHandler ch) throws SAXException {
		
		ch.startDocument();	
        ch.startElement("", "context", "context", new AttributesImpl());
        
        for (String name: context.keySet() ) {
        	
        	AttributesImpl attr = new AttributesImpl();
        	attr.addAttribute("", "name",  "name", "String",  name);
			ch.startElement("", "object", "object", attr);
			
			if ( contextText != null ) {
				
				Set<String> textSet = contextText.get(name);
				
				if ( textSet != null ) {
					
					for ( String text: textSet ) {
						
						ch.startElement("", "text", "text", new AttributesImpl());
						ch.characters(text.toCharArray(), 0, text.length());
						ch.endElement("", "text", "text");
					}
				}				
			}
        	
        	Set<String> attributes = context.get(name);
        	
        	for ( String attribute: attributes ) {
        		
				ch.startElement("", "attribute", "attribute", new AttributesImpl());
				ch.characters(attribute.toCharArray(), 0, attribute.length());
				ch.endElement("", "attribute", "attribute");
        	}
        	
			ch.endElement("", "object", "object");
        }

        ch.endElement("", "context", "context");
		ch.endDocument();
	}

	
	public static Map<String, Set<String>> loadContextFromFile(FileInputStream input) throws ParserConfigurationException, SAXException, IOException {
		
		ContextBuilder builder = new ContextBuilder();
		SAXParserFactory factory = SAXParserFactory.newInstance();
		SAXParser parser = factory.newSAXParser();
		XMLReader reader = parser.getXMLReader();
		reader.setContentHandler(builder);
		reader.parse(new InputSource(input));
		
		return builder.getContext();
	}
}
