package com.finance.service;

import com.finance.exception.InvalidTransactionDataException;
import com.finance.model.Transaction;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlManager {

    public void saveTransactionsToXml(List<Transaction> transactions, String filePath) {
        try (OutputStream out = new FileOutputStream(filePath)) {
            XMLStreamWriter writer = XMLOutputFactory.newInstance().createXMLStreamWriter(out, "UTF-8");
            try {
                writer.writeStartDocument("UTF-8", "1.0");
                writer.writeStartElement("FinanceCatalogue");
                for (Transaction transaction : transactions) {
                    writer.writeCharacters("\n  ");
                    writer.writeStartElement("Transaction");
                    if (transaction.getId() != null) {
                        writer.writeAttribute("id", String.valueOf(transaction.getId()));
                    }
                    writeField(writer, "Title", transaction.getTitle());
                    writeField(writer, "Amount", String.valueOf(transaction.getAmount()));
                    writeField(writer, "Category", transaction.getCategory());
                    writeField(writer, "Date", String.valueOf(transaction.getDate()));
                    writer.writeCharacters("\n  ");
                    writer.writeEndElement();
                }
                writer.writeCharacters("\n");
                writer.writeEndElement();
                writer.writeEndDocument();
            } finally {
                writer.close();
            }
            System.out.println("Zapisano " + transactions.size() + " transakcji do: " + filePath);
        } catch (XMLStreamException | IOException e) {
            System.err.println("Błąd zapisu XML: " + e.getMessage());
        }
    }

    private void writeField(XMLStreamWriter writer, String name, String value) throws XMLStreamException {
        writer.writeCharacters("\n    ");
        writer.writeStartElement(name);
        writer.writeCharacters(value);
        writer.writeEndElement();
    }

    public void displayXml(String filePath) {
        try {
            Files.readAllLines(Paths.get(filePath)).forEach(System.out::println);
        } catch (IOException e) {
            System.err.println("Błąd odczytu pliku: " + e.getMessage());
        }
    }

    public List<Transaction> readTransactionsFromXml(String filePath) {
        List<Transaction> result = new ArrayList<>();
        try (InputStream in = new FileInputStream(filePath)) {
            XMLStreamReader reader = XMLInputFactory.newInstance().createXMLStreamReader(in);
            try {
                Map<String, String> fields = new HashMap<>();
                int recordNo = 0;

                while (reader.hasNext()) {
                    int event = reader.next();

                    if (event == XMLStreamConstants.START_ELEMENT) {
                        String name = reader.getLocalName();
                        if ("Transaction".equals(name)) {
                            fields.clear();
                            fields.put("id", reader.getAttributeValue(null, "id"));
                            recordNo++;
                        } else if (!"FinanceCatalogue".equals(name)) {
                            fields.put(name, reader.getElementText().trim());
                        }
                    } else if (event == XMLStreamConstants.END_ELEMENT
                            && "Transaction".equals(reader.getLocalName())) {
                        try {
                            result.add(createTransaction(fields));
                        } catch (InvalidTransactionDataException e) {
                            System.err.println("[OSTRZEŻENIE] Rekord nr " + recordNo
                                    + " - utworzenie obiektu niemożliwe: " + e.getMessage());
                        }
                    }
                }
            } finally {
                reader.close();
            }
        } catch (XMLStreamException | IOException e) {
            System.err.println("Błąd odczytu XML: " + e.getMessage());
        }
        return result;
    }

    private Transaction createTransaction(Map<String, String> fields) throws InvalidTransactionDataException {
        String title = fields.get("Title");
        String category = fields.get("Category");

        if (title == null || title.isEmpty()) {
            throw new InvalidTransactionDataException("Brak tytułu");
        }
        if (category == null || category.isEmpty()) {
            throw new InvalidTransactionDataException("Brak kategorii");
        }

        double amount;
        try {
            amount = Double.parseDouble(fields.get("Amount"));
        } catch (NullPointerException | NumberFormatException e) {
            throw new InvalidTransactionDataException("Niepoprawna lub brakująca kwota");
        }
        if (amount <= 0) {
            throw new InvalidTransactionDataException("Kwota musi być większa od zera");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(fields.get("Date"));
        } catch (Exception e) {
            throw new InvalidTransactionDataException("Niepoprawna lub brakująca data");
        }

        Transaction transaction = new Transaction(title, amount, category, date);

        String idStr = fields.get("id");
        if (idStr != null && !idStr.isEmpty()) {
            try {
                transaction.setId(Long.parseLong(idStr));
            } catch (NumberFormatException e) {
                throw new InvalidTransactionDataException("Niepoprawne id: '" + idStr + "'");
            }
        }
        return transaction;
    }
}