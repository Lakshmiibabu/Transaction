package com.luminar.service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luminar.entity.Account;
import com.luminar.entity.Transaction;
import com.luminar.entity.User;
import com.luminar.repository.AccountRepository;
import com.luminar.repository.TransactionRepository;
import com.luminar.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // 🔹 1. Register
    public User register(User user) {
        String otp = String.valueOf(100000 + new Random().nextInt(900000)); // 6 digit OTP

        user.setOtp(otp);
        user.setVerified(false);

        return userRepository.save(user);
    }

    // 🔹 2. Verify OTP
    public String verifyOtp(String mobile, String otp) {

        Optional<User> optionalUser = userRepository.findByMobile(mobile);

        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        if (user.getOtp().equals(otp)) {

            user.setVerified(true);
            userRepository.save(user);

            // create account only if not exists
            Optional<Account> existingAccount = accountRepository.findByUserId(user.getId());

            if (existingAccount.isEmpty()) {
                Account acc = new Account();
                acc.setUser(user);
                acc.setBalance(1000);
                accountRepository.save(acc);
            }

            return "User verified!";
        }

        return "Invalid OTP";
    }

    // 🔹 3. Login
    public String login(String mobile) {

        Optional<User> optionalUser = userRepository.findByMobile(mobile);

        if (optionalUser.isEmpty()) {
            return "User not found";
        }

        User user = optionalUser.get();

        if (!user.isVerified()) {
            return "User not verified";
        }

        return "Login successful for " + user.getName();
    }

    // 🔹 4. Transfer (IMPORTANT)
    @Transactional
    public String transfer(Long senderId, Long receiverId, double amount) {

        Optional<Account> senderOpt = accountRepository.findByUserId(senderId);
        Optional<Account> receiverOpt = accountRepository.findByUserId(receiverId);

        if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
            return "Account not found";
        }

        Account sender = senderOpt.get();
        Account receiver = receiverOpt.get();

        if (sender.getBalance() < amount) {
            return "Insufficient balance";
        }

        // money transfer
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        accountRepository.save(sender);
        accountRepository.save(receiver);

        // save transaction
        Transaction t = new Transaction();
        t.setSenderId(senderId);
        t.setReceiverId(receiverId);
        t.setAmount(amount);

        transactionRepository.save(t);

        return "Transfer successful";
    }

    // 🔹 5. Transaction History
    public List<Transaction> getTransactions(Long userId) {
        return transactionRepository.findBySenderIdOrReceiverId(userId, userId);
    }

	
}