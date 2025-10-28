package ch.bzz.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class JournalEntry {
    private LocalDate date;           // Buchungsdatum
    private String documentNumber;    // Belegnummer
    private String text;              // Buchungstext
    private String debitAccount;      // Soll-Konto (account number)
    private String creditAccount;     // Haben-Konto (account number)
    private BigDecimal amount;        // Betrag (CHF)

    public JournalEntry() {}

    public JournalEntry(LocalDate date,
                        String documentNumber,
                        String text,
                        String debitAccount,
                        String creditAccount,
                        BigDecimal amount) {
        this.date = date;
        this.documentNumber = documentNumber;
        this.text = text;
        this.debitAccount = debitAccount;
        this.creditAccount = creditAccount;
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDebitAccount() {
        return debitAccount;
    }

    public void setDebitAccount(String debitAccount) {
        this.debitAccount = debitAccount;
    }

    public String getCreditAccount() {
        return creditAccount;
    }

    public void setCreditAccount(String creditAccount) {
        this.creditAccount = creditAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}



