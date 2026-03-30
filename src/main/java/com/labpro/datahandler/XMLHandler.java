package com.labpro.datahandler;

import com.labpro.controller.components.*;
import com.labpro.controller.components.Date;
import com.labpro.enumeration.*;
import com.labpro.controller.*;
import com.labpro.interfaces.adapter.DataManagerAdapter;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class XMLHandler implements DataManagerAdapter {

    public Repository<String, Account> importAccounts(String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        Repository<String, Account> repo = new Repository<>();
        try {
            Document doc = loadXML(path);
            NodeList list = doc.getElementsByTagName("account");

            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);

                String username = el.getElementsByTagName("username").item(0).getTextContent();
                String password = el.getElementsByTagName("password").item(0).getTextContent();
                String profilePicture = el.getElementsByTagName("profilePicture").item(0).getTextContent();
                String accountType = el.getElementsByTagName("accountType").item(0).getTextContent();

                repo.upsert(new Account(username, password, profilePicture, AccountType.valueOf(accountType)));
            }
        } catch (Exception e) {
            System.err.println("Failed to parse account data: " + e.getMessage());
        }
        return repo;
    }

    public Repository<Integer, ShipmentRaw> importShipments(String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        Repository<Integer, ShipmentRaw> repo = new Repository<>();
        try {
            Document doc = loadXML(path);
            NodeList list = doc.getElementsByTagName("shipment");

            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);

                Integer id = Integer.parseInt(el.getElementsByTagName("shipmentID").item(0).getTextContent());
                String receiptNumber = el.getElementsByTagName("receiptNumber").item(0).getTextContent();
                Address origin = parseAddress((Element) el.getElementsByTagName("origin").item(0));
                Address destination = parseAddress((Element) el.getElementsByTagName("destination").item(0));
                ShipmentStatus status = ShipmentStatus.valueOf(el.getElementsByTagName("status").item(0).getTextContent());
                String creationStr = el.getElementsByTagName("creationDate").item(0).getTextContent();
                LocalDateTime creation = LocalDateTime.parse(creationStr, TimeFormatter.DATE_TIME_FORMATTER);
                String updateStr = el.getElementsByTagName("updateDate").item(0).getTextContent();
                LocalDateTime update = LocalDateTime.parse(updateStr, TimeFormatter.DATE_TIME_FORMATTER);

                String senderName = el.getElementsByTagName("senderName").item(0).getTextContent();
                String senderPhone = el.getElementsByTagName("senderPhoneNumber").item(0).getTextContent();
                String receiverName = el.getElementsByTagName("receiverName").item(0).getTextContent();
                String receiverPhone = el.getElementsByTagName("receiverPhoneNumber").item(0).getTextContent();

                List<Integer> parcels = new ArrayList<>();
                NodeList parcelNodes = el.getElementsByTagName("parcelID");
                for (int j = 0; j < parcelNodes.getLength(); j++) {
                    parcels.add(Integer.parseInt(parcelNodes.item(j).getTextContent()));
                }

                String courier = getOptionalText(el, "courier");

                Element customsEl = (Element) el.getElementsByTagName("customsInformation").item(0);
                String taxCode = customsEl != null ? getOptionalText(customsEl, "taxCode") : null;
                String taxDoc = customsEl != null ? getOptionalText(customsEl, "taxDocument") : null;

                List<ShipmentLogEntry> logs = new ArrayList<>();
                NodeList logNodes = el.getElementsByTagName("logEntry");
                for (int j = 0; j < logNodes.getLength(); j++) {
                    Node node = logNodes.item(j);
                    if (node instanceof Element logEl) {
                        try {
                            LocalDateTime time = LocalDateTime.parse(Objects.requireNonNull(getOptionalText(logEl, "time")), TimeFormatter.DATE_TIME_FORMATTER);
                            ShipmentStatus entryStatus = ShipmentStatus.valueOf(getOptionalText(logEl, "entryStatus"));
                            String message = getOptionalText(logEl, "message");
                            logs.add(new ShipmentLogEntry(time, entryStatus, message));
                        } catch (Exception ex) {
                            System.err.println("Skipping malformed logEntry: " + ex.getMessage());
                        }
                    }
                }

                ShipmentRaw raw = new ShipmentRaw(id, receiptNumber, origin, destination, status, creation, update,
                        senderName, senderPhone, receiverName, receiverPhone, parcels, courier, taxCode, taxDoc);
                raw.setLogEntries(logs);

                repo.upsert(raw);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse shipment data: " + e.getMessage());
        }
        return repo;
    }

    public Repository<Integer, Parcel> importParcels(String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        Repository<Integer, Parcel> repo = new Repository<>();
        try {
            Document doc = loadXML(path);
            NodeList list = doc.getElementsByTagName("parcel");

            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);
                Integer id = Integer.parseInt(el.getElementsByTagName("parcelID").item(0).getTextContent());

                Element dim = (Element) el.getElementsByTagName("dimension").item(0);
                Dimension d = new Dimension(
                        Integer.parseInt(dim.getElementsByTagName("length").item(0).getTextContent()),
                        Integer.parseInt(dim.getElementsByTagName("width").item(0).getTextContent()),
                        Integer.parseInt(dim.getElementsByTagName("height").item(0).getTextContent()));

                Integer weight = Integer.parseInt(el.getElementsByTagName("weight").item(0).getTextContent());
                String type = el.getElementsByTagName("itemType").item(0).getTextContent();
                ParcelStatus status = ParcelStatus.valueOf(el.getElementsByTagName("status").item(0).getTextContent());

                Parcel parcel = new Parcel();
                parcel.setParcelID(id);
                parcel.setDimension(d);
                parcel.setWeight(weight);
                parcel.setItemType(type);
                parcel.setParcelStatus(status);

                repo.upsert(parcel);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse parcel data: " + e.getMessage());
        }
        return repo;
    }

    public Repository<String, Courier> importCouriers(String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        Repository<String, Courier> repo = new Repository<>();
        try {
            Document doc = loadXML(path);
            NodeList list = doc.getElementsByTagName("courier");

            for (int i = 0; i < list.getLength(); i++) {
                Element el = (Element) list.item(i);
                String username = el.getElementsByTagName("username").item(0).getTextContent();
                String fullName = el.getElementsByTagName("fullName").item(0).getTextContent();
                Date birth = parseDate((Element) el.getElementsByTagName("birthDate").item(0));
                Gender gender = Gender.valueOf(el.getElementsByTagName("gender").item(0).getTextContent());
                String photo = getOptionalText(el, "photo");
                boolean isActive = Boolean.parseBoolean(el.getElementsByTagName("isActive").item(0).getTextContent());
                Date joinDate = parseDate((Element) el.getElementsByTagName("joinDate").item(0));

                Courier c = new Courier();
                c.setUsername(username);
                c.setFullName(fullName);
                c.setBirthDate(birth);
                c.setGender(gender);
                c.setPhoto(photo);
                c.setActive(isActive);
                c.setJoinDate(joinDate);

                repo.upsert(c);
            }
        } catch (Exception e) {
            System.err.println("Failed to parse courier data: " + e.getMessage());
        }
        return repo;
    }

    public Setting importSetting(String path){
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            Document doc = loadXML(path);
            Element root = doc.getDocumentElement();

            String dataPath = root.getElementsByTagName("dataPath").item(0).getTextContent();
            String fileFormat = root.getElementsByTagName("fileFormat").item(0).getTextContent();
            Integer autoSave = Integer.parseInt(root.getElementsByTagName("autoSaveInterval").item(0).getTextContent());
            String theme = root.getElementsByTagName("theme").item(0).getTextContent();

            List<String> plugins = new ArrayList<>();
            NodeList pluginList = ((Element) root.getElementsByTagName("plugins").item(0)).getElementsByTagName("plugin");
            for (int i = 0; i < pluginList.getLength(); i++) {
                plugins.add(pluginList.item(i).getTextContent());
            }

            return new Setting(dataPath, fileFormat, plugins, autoSave, theme);

        } catch (Exception e) {
            System.err.println("Error reading settings XML: " + e.getMessage());
            return null;
        }
    }

    public boolean saveAccounts(Repository<String, Account> rep, String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
            Document doc = docBuilder.newDocument();
            Element root = doc.createElement("accounts");
            doc.appendChild(root);

            for (Account a : rep.getAllAsList()) {
                Element acc = doc.createElement("account");

                Element username = doc.createElement("username");
                username.setTextContent(a.getUsername());
                acc.appendChild(username);

                Element password = doc.createElement("password");
                password.setTextContent(a.getPassword());
                acc.appendChild(password);

                Element picture = doc.createElement("profilePicture");
                picture.setTextContent(a.getProfilePicture());
                acc.appendChild(picture);

                Element type = doc.createElement("accountType");
                type.setTextContent(a.getAccountType().name());
                acc.appendChild(type);

                root.appendChild(acc);
            }

            saveXMLDocument(doc, path);
            return true;
        } catch (Exception e) {
            System.err.println("Error saving accounts XML: " + e.getMessage());
            return false;
        }
    }

    public boolean saveShipments(Repository<Integer, Shipment> rep, String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = docBuilder.newDocument();
            Element root = doc.createElement("shipments");
            doc.appendChild(root);

            for (Shipment s : rep.getAllAsList()) {
                Element shipment = doc.createElement("shipment");

                appendTextElement(doc, shipment, "shipmentID", s.getShipmentID().toString());
                appendTextElement(doc, shipment, "receiptNumber", s.getReceiptNumber());
                shipment.appendChild(mapAddress(doc, "origin", s.getOrigin()));
                shipment.appendChild(mapAddress(doc, "destination", s.getDestination()));
                appendTextElement(doc, shipment, "status", s.getStatus().name());
                shipment.appendChild(mapDateTime(doc, "creationDate", s.getCreationDate()));
                shipment.appendChild(mapDateTime(doc, "updateDate", s.getUpdateDate()));
                appendTextElement(doc, shipment, "senderName", s.getSenderName());
                appendTextElement(doc, shipment, "senderPhoneNumber", s.getSenderPhoneNumber());
                appendTextElement(doc, shipment, "receiverName", s.getReceiverName());
                appendTextElement(doc, shipment, "receiverPhoneNumber", s.getReceiverPhoneNumber());

                Element parcels = doc.createElement("parcels");
                for (Parcel p : s.getParcels()) {
                    appendTextElement(doc, parcels, "parcelID", p.getParcelID().toString());
                }
                shipment.appendChild(parcels);

                appendTextElement(doc, shipment, "courier", s.getCourier() != null ? s.getCourier().getUsername() : "");

                if (s instanceof InternationalShipment international) {
                    CustomsInformation ci = international.getCustomsInformation();
                    Element customs = doc.createElement("customsInformation");
                    appendTextElement(doc, customs, "taxCode", ci.getTaxCode());
                    appendTextElement(doc, customs, "taxDocument", ci.getTaxDocument());
                    shipment.appendChild(customs);
                }

                List<ShipmentLogEntry> logs = s.getLogEntries();
                if (logs != null && !logs.isEmpty()) {
                    Element logsEl = doc.createElement("logEntries");
                    for (ShipmentLogEntry log : logs) {
                        Element logEl = doc.createElement("logEntry");
                        appendTextElement(doc, logEl, "time", log.getTime().format(TimeFormatter.DATE_TIME_FORMATTER));
                        appendTextElement(doc, logEl, "entryStatus", log.getEntryStatus().name());
                        appendTextElement(doc, logEl, "message", log.getMessage());
                        logsEl.appendChild(logEl);
                    }
                    shipment.appendChild(logsEl);
                }

                root.appendChild(shipment);
            }

            saveXMLDocument(doc, path);
            return true;
        } catch (Exception e) {
            System.err.println("Error saving shipments XML: " + e.getMessage());
            return false;
        }
    }

    public boolean saveParcels(Repository<Integer, Parcel> rep, String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = docBuilder.newDocument();
            Element root = doc.createElement("parcels");
            doc.appendChild(root);

            for (Parcel p : rep.getAllAsList()) {
                Element parcel = doc.createElement("parcel");

                appendTextElement(doc, parcel, "parcelID", p.getParcelID().toString());
                Element dim = doc.createElement("dimension");
                appendTextElement(doc, dim, "length", String.valueOf(p.getDimension().getLength()));
                appendTextElement(doc, dim, "width", String.valueOf(p.getDimension().getWidth()));
                appendTextElement(doc, dim, "height", String.valueOf(p.getDimension().getHeight()));
                parcel.appendChild(dim);

                appendTextElement(doc, parcel, "weight", String.valueOf(p.getWeight()));
                appendTextElement(doc, parcel, "itemType", p.getItemType());
                appendTextElement(doc, parcel, "status", p.getParcelStatus().name());

                root.appendChild(parcel);
            }

            saveXMLDocument(doc, path);
            return true;
        } catch (Exception e) {
            System.err.println("Error saving parcels XML: " + e.getMessage());
            return false;
        }
    }

    public boolean saveCouriers(Repository<String, Courier> rep, String path) {
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = docBuilder.newDocument();
            Element root = doc.createElement("couriers");
            doc.appendChild(root);

            for (Courier c : rep.getAllAsList()) {
                Element courier = doc.createElement("courier");

                appendTextElement(doc, courier, "username", c.getUsername());
                appendTextElement(doc, courier, "fullName", c.getFullName());
                courier.appendChild(mapDate(doc, "birthDate", c.getBirthDate()));
                appendTextElement(doc, courier, "gender", c.getGender().name());
                appendTextElement(doc, courier, "photo", c.getPhoto());
                appendTextElement(doc, courier, "isActive", String.valueOf(c.isActive()));
                courier.appendChild(mapDate(doc, "joinDate", c.getJoinDate()));

                root.appendChild(courier);
            }

            saveXMLDocument(doc, path);
            return true;
        } catch (Exception e) {
            System.err.println("Error saving couriers XML: " + e.getMessage());
            return false;
        }
    }

    public boolean saveSetting(Setting setting, String path){
        if (!path.endsWith(".xml")) {
            path += ".xml";
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("setting");
            doc.appendChild(root);

            Element dataPath = doc.createElement("dataPath");
            dataPath.setTextContent(setting.getDataPath());
            root.appendChild(dataPath);

            Element fileFormat = doc.createElement("fileFormat");
            fileFormat.setTextContent(setting.getFileFormat());
            root.appendChild(fileFormat);

            Element autoSave = doc.createElement("autoSaveInterval");
            autoSave.setTextContent(String.valueOf(setting.getAutoSaveInterval()));
            root.appendChild(autoSave);

            Element theme = doc.createElement("theme");
            theme.setTextContent(setting.getTheme());
            root.appendChild(theme);

            Element plugins = doc.createElement("plugins");
            if (setting.getPlugins() != null) {
                for (String plugin : setting.getPlugins()) {
                    Element pluginElement = doc.createElement("plugin");
                    pluginElement.setTextContent(plugin);
                    plugins.appendChild(pluginElement);
                }
            }
            root.appendChild(plugins);

            saveXMLDocument(doc, path);
            return true;

        } catch (Exception e) {
            System.err.println("Error saving settings XML: " + e.getMessage());
            return false;
        }
    }

    private Document loadXML(String path) throws Exception {
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(path));
    }

    private void saveXMLDocument(Document doc, String path) throws TransformerException {
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        DOMSource source = new DOMSource(doc);
        StreamResult result = new StreamResult(new File(path));
        transformer.transform(source, result);
    }

    private void appendTextElement(Document doc, Element parent, String name, String value) {
        Element el = doc.createElement(name);
        el.setTextContent(value != null ? value : "");
        parent.appendChild(el);
    }

    private Element mapDateTime(Document doc, String tagName, LocalDateTime dateTime) {
        Element el = doc.createElement(tagName);
        el.setTextContent(dateTime.format(TimeFormatter.DATE_TIME_FORMATTER));
        return el;
    }

    private Element mapDate(Document doc, String name, Date date) {
        Element dateElem = doc.createElement(name);
        appendTextElement(doc, dateElem, "day", String.valueOf(date.getDay()));
        appendTextElement(doc, dateElem, "month", String.valueOf(date.getMonth()));
        appendTextElement(doc, dateElem, "year", String.valueOf(date.getYear()));
        return dateElem;
    }

    private Element mapAddress(Document doc, String name, Address addr) {
        Element el = doc.createElement(name);
        appendTextElement(doc, el, "country", addr.getCountry());
        appendTextElement(doc, el, "postalCode", addr.getPostalCode());
        appendTextElement(doc, el, "city", addr.getCity());
        appendTextElement(doc, el, "street", addr.getStreet());
        return el;
    }

    private Address parseAddress(Element el) {
        return new Address(
                el.getElementsByTagName("country").item(0).getTextContent(),
                el.getElementsByTagName("postalCode").item(0).getTextContent(),
                el.getElementsByTagName("city").item(0).getTextContent(),
                el.getElementsByTagName("street").item(0).getTextContent());
    }

    private Date parseDate(Element el) {
        return new Date(
                Integer.parseInt(el.getElementsByTagName("day").item(0).getTextContent()),
                Integer.parseInt(el.getElementsByTagName("month").item(0).getTextContent()),
                Integer.parseInt(el.getElementsByTagName("year").item(0).getTextContent()));
    }

    private String getOptionalText(Element el, String tag) {
        Node n = el.getElementsByTagName(tag).item(0);
        return n != null ? n.getTextContent() : null;
    }
}
