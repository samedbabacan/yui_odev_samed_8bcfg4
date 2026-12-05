package com.example.moneytransfer.Controller;

import com.example.moneytransfer.service.FailedTransactionService;
import com.example.moneytransfer.service.TransferService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;
    private final FailedTransactionService failedTransactionService;

    public TransferController(TransferService transferService,
                              FailedTransactionService failedTransactionService) {
        this.transferService = transferService;
        this.failedTransactionService = failedTransactionService;
    }

    record TransferRequest(Long fromId, Long toId, BigDecimal amount) { }

    @PostMapping
    public String transfer(@RequestBody TransferRequest request) {
        try {
            transferService.transfer(request.fromId(), request.toId(), request.amount());
        } catch (IllegalArgumentException e) {
            failedTransactionService.recordFailedTransfer(
                    request.fromId(), request.toId(), request.amount(), e.getMessage());
            throw e;
        }
        return "Transfer başarılı";
    }
}