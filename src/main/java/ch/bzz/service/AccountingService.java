package ch.bzz.service;

import ch.bzz.model.Account;
import ch.bzz.model.AccountType;
import ch.bzz.model.JournalEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AccountingService {
    private final Map<String, Account> accountNumberToAccount = new HashMap<>();
    private final List<JournalEntry> journalEntries = new ArrayList<>();

    public AccountingService() {
        seedChartOfAccounts();
        seedJournalEntries();
        log.info("AccountingService initialized with {} accounts and {} journal entries",
                accountNumberToAccount.size(), journalEntries.size());
    }

    private void seedChartOfAccounts() {
        addAccount(new Account("1000", "Kasse", AccountType.ASSET));
        addAccount(new Account("1020", "Bank", AccountType.ASSET));
        addAccount(new Account("2000", "Vereinsvermögen", AccountType.LIABILITY));
        addAccount(new Account("2300", "Verbindlichkeiten/Kreditoren", AccountType.LIABILITY));
        addAccount(new Account("3000", "Mitgliederbeiträge", AccountType.REVENUE));
        addAccount(new Account("3100", "Spenden", AccountType.REVENUE));
        addAccount(new Account("4800", "Veranstaltungen", AccountType.EXPENSE));
        addAccount(new Account("4950", "Bankgebühren", AccountType.EXPENSE));
    }

    private void seedJournalEntries() {
        journalEntries.add(new JournalEntry(
                LocalDate.of(2025, 10, 21),
                "0001",
                "Bargeld abgehoben",
                "1000", // Soll Kasse
                "1020", // Haben Bank
                new BigDecimal("200.00")
        ));
    }

    private void addAccount(Account account) {
        accountNumberToAccount.put(account.getNumber(), account);
    }

    public List<Account> getAccounts() {
        return accountNumberToAccount.values().stream()
                .sorted(Comparator.comparing(Account::getNumber))
                .collect(Collectors.toList());
    }

    public List<JournalEntry> getJournal() {
        return journalEntries.stream()
                .sorted(Comparator.comparing(JournalEntry::getDate).thenComparing(JournalEntry::getDocumentNumber))
                .collect(Collectors.toList());
    }

    public Map<String, BigDecimal> calculateTrialBalances() {
        Map<String, BigDecimal> balances = new HashMap<>();
        // initialize all with zero
        for (String accountNumber : accountNumberToAccount.keySet()) {
            balances.put(accountNumber, BigDecimal.ZERO);
        }
        for (JournalEntry entry : journalEntries) {
            BigDecimal amount = entry.getAmount();
            // Debit increases: Assets, Expenses
            // Credit increases: Liabilities, Revenues
            Account debit = accountNumberToAccount.get(entry.getDebitAccount());
            Account credit = accountNumberToAccount.get(entry.getCreditAccount());

            if (debit != null) {
                BigDecimal current = balances.get(debit.getNumber());
                balances.put(debit.getNumber(), current.add(amount));
            }
            if (credit != null) {
                BigDecimal current = balances.get(credit.getNumber());
                balances.put(credit.getNumber(), current.subtract(amount));
            }
        }
        return balances;
    }

    public List<BalanceLine> getBalanceSheet() {
        Map<String, BigDecimal> balances = calculateTrialBalances();
        List<BalanceLine> result = new ArrayList<>();
        for (Account account : getAccounts()) {
            BigDecimal balance = balances.getOrDefault(account.getNumber(), BigDecimal.ZERO);
            if (account.getType() == AccountType.ASSET && balance.compareTo(BigDecimal.ZERO) > 0) {
                result.add(new BalanceLine(account.getNumber() + " " + account.getName(), balance));
            }
            if (account.getType() == AccountType.LIABILITY && balance.compareTo(BigDecimal.ZERO) < 0) {
                result.add(new BalanceLine(account.getNumber() + " " + account.getName(), balance.abs()));
            }
        }
        return result;
    }

    public List<BalanceLine> getIncomeStatementExpenses() {
        Map<String, BigDecimal> balances = calculateTrialBalances();
        List<BalanceLine> result = new ArrayList<>();
        for (Account account : getAccounts()) {
            if (account.getType() == AccountType.EXPENSE) {
                BigDecimal balance = balances.getOrDefault(account.getNumber(), BigDecimal.ZERO);
                if (balance.compareTo(BigDecimal.ZERO) > 0) {
                    result.add(new BalanceLine(account.getNumber() + " " + account.getName(), balance));
                }
            }
        }
        return result;
    }

    public List<BalanceLine> getIncomeStatementRevenues() {
        Map<String, BigDecimal> balances = calculateTrialBalances();
        List<BalanceLine> result = new ArrayList<>();
        for (Account account : getAccounts()) {
            if (account.getType() == AccountType.REVENUE) {
                BigDecimal balance = balances.getOrDefault(account.getNumber(), BigDecimal.ZERO);
                if (balance.compareTo(BigDecimal.ZERO) < 0) {
                    result.add(new BalanceLine(account.getNumber() + " " + account.getName(), balance.abs()));
                }
            }
        }
        return result;
    }

    public record BalanceLine(String label, BigDecimal amount) {}
}



