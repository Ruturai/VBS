package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")

public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. "+obj.getAmount()+" Deposited Successfully");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Deposited Successfully";
    }
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() - obj.getAmount();
        if(newBalance<0) return"Insufficient balance";
        user.setBalance(newBalance);
        userRepo.save(user);

        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs. "+obj.getAmount()+" Withdrawal Successful");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Withdrawal Successful";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> setPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj)
    {
        User sender= userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if(rec==null) return "Recipient Not Found";
        if(obj.getAmount() <= 0 || !Double.isFinite(obj.getAmount()))
            return "Enter a valid transfer amount";

        if(obj.getId()==rec.getId())
            return "Self transfer is not possible";

        if(sender.getBalance() < obj.getAmount())
            return "Insufficient balance";

        double sbalance = sender.getBalance() - obj.getAmount();
        sender.setBalance(sbalance);
        double rbalance = rec.getBalance() + obj.getAmount();
        rec.setBalance(rbalance);
        userRepo.save(rec);
        userRepo.save(sender);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs "+obj.getAmount()+" Sent to "+ obj.getUsername());
        t1.setUserId(obj.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rbalance);
        t2.setDescription("Rs "+obj.getAmount()+" Received from "+ sender.getUsername());
        t2.setUserId(rec.getId());
        transactionRepo.save(t1);
        transactionRepo.save(t2);

        return "Transfer Completed Successful";

    }
}

