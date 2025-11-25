package com.shubham.splitIt.service.group;

import com.shubham.splitIt.model.group.GroupRequestDto;
import com.shubham.splitIt.model.group.GroupResponseDto;
import com.shubham.splitIt.model.group.UserUserRelationship;
import com.shubham.splitIt.model.user.UserRequestDto;

import java.util.List;
import java.util.Set;

public interface GroupService {
    GroupResponseDto createGroup(GroupRequestDto groupRequestDto) throws Exception;
    GroupResponseDto addMemberToGroup(Long groupId, Set<Long> userIds);
    void removeMemberFromGroup(Long groupId, UserRequestDto user);
    GroupResponseDto getAllGroupsOfUser(UserRequestDto userRequestDto);
    GroupResponseDto getGroupById(Long groupId);
    GroupResponseDto updateGroup(Long groupId, GroupRequestDto updatedGroupRequestDto);
    void deleteGroup(Long groupId);

    List<UserUserRelationship> getDebtsRelation(Long groupId);
}
