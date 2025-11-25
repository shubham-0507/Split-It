package com.shubham.splitIt.service.split.impl;

import com.shubham.splitIt.enums.SplitTypeEnum;
import com.shubham.splitIt.model.DebtUser;
import com.shubham.splitIt.model.Expense;
import com.shubham.splitIt.model.Split;
import com.shubham.splitIt.model.exepense.DebtUserDto;
import com.shubham.splitIt.model.exepense.PayerDto;
import com.shubham.splitIt.model.exepense.SplitDetails;
import com.shubham.splitIt.model.group.GroupResponseDto;
import com.shubham.splitIt.model.user.UserResponseDto;
import com.shubham.splitIt.repository.UserRepository;
import com.shubham.splitIt.service.split.SplitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class EquallySplitService implements SplitService {
    private static final SplitTypeEnum SPLIT_TYPE = SplitTypeEnum.EQUALLY;

    @Autowired
    private UserRepository userRepository;

    @Override
    public SplitTypeEnum getType(){
        return SPLIT_TYPE;
    }

    @Override
    public List<Split> createSplits(List<SplitDetails> splitDetails, GroupResponseDto group, Expense expense) {
        List<Split> splitList = new ArrayList<>();
        for (SplitDetails splitDetail : splitDetails) {
            for (PayerDto payerDto : splitDetail.getPayerDtos()) {
                Split split = new Split();
                UserResponseDto user = group.getUserSet().stream().filter(u -> u.getId().equals(payerDto.getUserId())).findFirst().get();
                split.setPayer(userRepository.findById(user.getId()).get());
                split.setAmount(payerDto.getAmount());
                split.setGroupMembers(createDebtUser(payerDto, splitDetail.getDebtUserDtos()));
                split.setExpense(expense);
                split.setSplitType(SPLIT_TYPE);
                splitList.add(split);
            }
        }
        return splitList;
    }

    private List<DebtUser> createDebtUser(PayerDto payerDto, List<DebtUserDto> debtUserDtos) {
        List<DebtUser> debtUsers = new ArrayList<>();
        for (DebtUserDto debtUserDto : debtUserDtos) {
            DebtUser debtUser = new DebtUser();
            debtUser.setUser(userRepository.findById(debtUserDto.getUserId()).get());
            debtUser.setAmount(payerDto.getAmount().divide(BigDecimal.valueOf(debtUserDtos.size())));
            debtUsers.add(debtUser);
        }
        return debtUsers;
    }
}
