package bank.account.service;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import bank.account.dto.AccountResponse;

@Component
public class AccountCsvExporter {
    private static final CSVFormat FORMAT = CSVFormat.RFC4180.builder()
            .setHeader("id", "ownerName", "balance", "withdrawalLimit", "status", "openedAt")
            .get();

    public byte[] export(List<AccountResponse> accounts) {
        StringWriter out = new StringWriter();
        out.write('\uFEFF'); // BOM: helps Excel read Polish characters

        try (CSVPrinter printer = new CSVPrinter(out, FORMAT)) {
            for (AccountResponse a : accounts) {
                printer.printRecord(a.id(), a.ownerName(), a.balance(),
                        a.withdrawalLimit(), a.status(), a.openedAt());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }
}