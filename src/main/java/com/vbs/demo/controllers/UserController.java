package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.events.Event;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;


    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userRepo.save(user);
        return "Registered Successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) {
        User user = userRepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User Not Found";
        }
        if (!user.getPassword().equals(u.getPassword())) {
            return "Incorrect password";
        }
        if (!user.getRole().equals(u.getRole())) {
            return "Incorrect role";
        }
        return String.valueOf(user.getId());
    }

    @GetMapping("/get-details/{id}")
    public DisplayDto display(@PathVariable int id) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj) {
        User user = userRepo.findById(obj.getId())

                .orElseThrow(() -> new RuntimeException("user not found"));


        if (obj.getKey().equalsIgnoreCase("name")) {
            if (user.getName().equalsIgnoreCase(obj.getValue())) return "Name cannot be same";
            user.setName(obj.getValue());

        } else if (obj.getKey().equalsIgnoreCase("password")) {

            if (user.getPassword().equalsIgnoreCase(obj.getValue())) return "Password  cannot be same";
            user.setPassword(obj.getValue());

        } else if (obj.getKey().equalsIgnoreCase("email")) {
            if (user.getEmail().equalsIgnoreCase(obj.getValue())) return "Email cannot be same";
            User user2 = userRepo.findByEmail(obj.getValue());
            if (user2 != null) return "Email Already Exists";
            user.setEmail(obj.getValue());
        } else {
            return "Invalid key";

        }
        userRepo.save(user);
        return "Update completed Successfully";


    }

    @GetMapping("/users")
    public List<User> getAllusers(@RequestParam String sortBy, @RequestParam String order) {
        Sort sort;
        if (order.equals("desc")) {
            sort = Sort.by(sortBy).descending();

        } else {
            sort = Sort.by(sortBy).ascending();

        }
        return userRepo.findAllByRole("customer", sort);
    }

    @GetMapping("users/{Keyword}")
    public List<User> searchUser(@PathVariable String Keyword) {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(Keyword, "customer");
    }

    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId) {

        userRepo.save(user);
        History h1 = new History();
        h1.setDescription("Admin" + adminId +"  "+ "created user"+"  " + user.getUsername());
        historyRepo.save(h1);

        Transactions t = new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs. "+user.getBalance()+" Deposited Successfully");
        t.setUserId(user.getId());
        transactionRepo.save(t);
        return "User created Successfully";
    }
    @GetMapping("/histories")
    public List<History> getHistory()
    {
        return historyRepo.findAll();
    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")
    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("User not found"));
        if (user.getBalance()>0) return "Please empty account to delete";
        History h1 = new History();
        h1.setDescription("Admin" + adminId +"  "+ "deleted user"+"  " + user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted successfully";
    }
}
