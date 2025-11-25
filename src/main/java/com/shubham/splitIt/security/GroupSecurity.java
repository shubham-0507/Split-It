package com.shubham.splitIt.security;

import com.shubham.splitIt.model.Expense;
import com.shubham.splitIt.model.group.SplitItGroup;
import com.shubham.splitIt.model.user.User;
import com.shubham.splitIt.repository.ExpenseRepository;
import com.shubham.splitIt.repository.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("groupSecurity")
public class GroupSecurity {

    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private ExpenseRepository expenseRepository;

    public boolean checkUserMembership(Authentication authentication, Long groupId){
        Optional<SplitItGroup> SplitItGroup = groupRepository.findById(groupId);
        User loggedInUser = (User) authentication.getPrincipal();
        if(SplitItGroup.isEmpty())
            return false;
        return SplitItGroup.get().getUserSet().stream().anyMatch(user -> loggedInUser.getId().equals(user.getId()));
    }

    public boolean checkUserMembershipForExpense(Authentication authentication, Long expenseId){
        Optional<Expense> expenseOptional = expenseRepository.findById(expenseId);
        if(expenseOptional.isEmpty())
            return false;
        User loggedInUser = (User) authentication.getPrincipal();
        return expenseOptional.get().getGroup().getUserSet().stream().anyMatch(user -> loggedInUser.getId().equals(user.getId()));
    }
}
