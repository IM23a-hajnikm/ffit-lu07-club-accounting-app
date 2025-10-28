package ch.bzz.controller;

import ch.bzz.model.Account;
import ch.bzz.model.JournalEntry;
import ch.bzz.service.AccountingService;
import ch.bzz.service.AccountingService.BalanceLine;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AccountingController {
    private final AccountingService accountingService;

    public AccountingController(AccountingService accountingService) {
        this.accountingService = accountingService;
    }

    @GetMapping("/accounts")
    public List<Account> getAccounts() {
        return accountingService.getAccounts();
    }

    @GetMapping("/journal")
    public List<JournalEntry> getJournal() {
        return accountingService.getJournal();
    }

    @GetMapping("/balance-sheet")
    public List<BalanceLine> getBalanceSheet() {
        return accountingService.getBalanceSheet();
    }

    @GetMapping("/income-statement/expenses")
    public List<BalanceLine> getIncomeStatementExpenses() {
        return accountingService.getIncomeStatementExpenses();
    }

    @GetMapping("/income-statement/revenues")
    public List<BalanceLine> getIncomeStatementRevenues() {
        return accountingService.getIncomeStatementRevenues();
    }
}



