package com.shubham.splitIt.service.split;

import com.shubham.splitIt.enums.SplitTypeEnum;
import com.shubham.splitIt.model.Expense;
import com.shubham.splitIt.model.Split;
import com.shubham.splitIt.model.exepense.SplitDetails;
import com.shubham.splitIt.model.group.GroupResponseDto;

import java.util.List;

public interface SplitService {

    SplitTypeEnum getType();

    List<Split> createSplits(List<SplitDetails> splitDetails, GroupResponseDto group, Expense expense);
}
