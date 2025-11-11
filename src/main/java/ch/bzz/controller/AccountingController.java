package ch.bzz.controller;

import ch.bzz.model.Account;
import ch.bzz.model.JournalEntry;
import ch.bzz.service.AccountingService;
import ch.bzz.service.AccountingService.BalanceLine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
public class AccountingController {
    private final AccountingService accountingService;

    public AccountingController(AccountingService accountingService) {
        this.accountingService = accountingService;
    }

    @GetMapping("/accounts")
    public List<Account> getAccounts() {
        log.debug("GET /api/accounts");
        return accountingService.getAccounts();
    }

    @GetMapping("/journal")
    public List<JournalEntry> getJournal() {
        log.debug("GET /api/journal");
        return accountingService.getJournal();
    }

    @GetMapping("/balance-sheet")
    public List<BalanceLine> getBalanceSheet() {
        log.debug("GET /api/balance-sheet");
        return accountingService.getBalanceSheet();
    }

    @GetMapping("/income-statement/expenses")
    public List<BalanceLine> getIncomeStatementExpenses() {
        log.debug("GET /api/income-statement/expenses");
        return accountingService.getIncomeStatementExpenses();
    }

    @GetMapping("/income-statement/revenues")
    public List<BalanceLine> getIncomeStatementRevenues() {
        log.debug("GET /api/income-statement/revenues");
        return accountingService.getIncomeStatementRevenues();
    }
}



