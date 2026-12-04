package com.example.moneytransfer.Controller;

import com.example.moneytransfer.Service.TransferService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/transfers")

public class TransferController {
    private final TransferService transferService;
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    record TransferRequest(Long fromId, Long toId, BigDecimal amount) { }

    @PostMapping
    public String transfer(@RequestBody TransferRequest request) {
        transferService.transfer(request.fromId(), request.toId(), request.amount());
        return "Transfer başarılı.";
    }
}
