package com.shubham.splitIt.service.group.impl;

import com.shubham.splitIt.exception.GroupNotFoundException;
import com.shubham.splitIt.exception.UserNotFoundException;
import com.shubham.splitIt.model.Split;
import com.shubham.splitIt.model.group.GroupRequestDto;
import com.shubham.splitIt.model.group.GroupResponseDto;
import com.shubham.splitIt.model.group.SplitItGroup;
import com.shubham.splitIt.model.group.UserUserRelationship;
import com.shubham.splitIt.model.user.User;
import com.shubham.splitIt.model.user.UserRequestDto;
import com.shubham.splitIt.model.user.UserResponseDto;
import com.shubham.splitIt.repository.GroupRepository;
import com.shubham.splitIt.repository.UserRepository;
import com.shubham.splitIt.repository.UserUserRelationshipRepository;
import com.shubham.splitIt.service.group.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserUserRelationshipRepository userUserRelationshipRepository;

    @Override
    @Transactional
    public GroupResponseDto createGroup(GroupRequestDto groupRequestDto) throws Exception {
        SplitItGroup SplitItGroup = new SplitItGroup();
        SplitItGroup.setGroupName(groupRequestDto.getGroupName());
        SplitItGroup.setUserSet(fetchUserFromIds(groupRequestDto.getUserIds()));
//        SplitItGroup.setUserUserRelationShips();
        SplitItGroup = groupRepository.save(SplitItGroup);
        List<UserUserRelationship> userUserRelationships = createUserUserRelationShip(SplitItGroup.getUserSet(), SplitItGroup);
        try{
            userUserRelationshipRepository.saveAll(userUserRelationships);
        }catch (Exception e){
            System.out.println("asd");
            throw new Exception("Not possible to create");
        }
        SplitItGroup.setUserUserRelationShips(userUserRelationships);
        groupRepository.save(SplitItGroup);
        GroupResponseDto groupResponseDto = new GroupResponseDto();
        groupResponseDto.setGroupId(SplitItGroup.getId());
        groupResponseDto.setUserSet(SplitItGroup.getUserSet().stream().map(UserResponseDto::new).collect(Collectors.toSet()));
        groupResponseDto.setGroupName(SplitItGroup.getGroupName());
        return groupResponseDto;
    }

    @Override
    public GroupResponseDto addMemberToGroup(Long groupId, Set<Long> userIds) {
        SplitItGroup SplitItGroup = groupRepository.findById(groupId).orElseThrow(() -> new GroupNotFoundException("No Group Found with the groupId : " + groupId));
        Set<Long> alreadyAddedUserIds = SplitItGroup.getUserSet().stream().map(User::getId).collect(Collectors.toSet());
        Set<Long> x = userIds.stream().filter(userId -> !alreadyAddedUserIds.contains(userId)).collect(Collectors.toSet());
        List<User> newUserAdded = userRepository.findAllById(x);
        SplitItGroup.getUserSet().addAll(newUserAdded);
        List<UserUserRelationship> userUserRelationships = updateUserUserRelationship(SplitItGroup.getUserSet(), newUserAdded, SplitItGroup);
        SplitItGroup.getUserUserRelationShips().addAll(userUserRelationships);
        groupRepository.save(SplitItGroup);
        return new GroupResponseDto(SplitItGroup);
    }

    private List<UserUserRelationship> updateUserUserRelationship(Set<User> userSet, List<User> newUserAdded, SplitItGroup SplitItGroup) {
        List<UserUserRelationship> userUserRelationships = new ArrayList<>();
        Set<Long> newIds = newUserAdded.stream().map(User::getId).collect(Collectors.toSet());
        for (User user : userSet) {
            for(User user1: userSet){
                if(!newIds.contains(user.getId()) && !newIds.contains(user1.getId()))
                    continue;
                UserUserRelationship userUserRelationship = new UserUserRelationship();
                userUserRelationship.setUser1(user);
                userUserRelationship.setUser2(user1);
                userUserRelationship.setGroup(SplitItGroup);
                userUserRelationships.add(userUserRelationship);
            }
        }
        return userUserRelationships;
    }

    private List<UserUserRelationship> createUserUserRelationShip(Set<User> userSet, SplitItGroup SplitItGroup) {
        List<UserUserRelationship> userUserRelationships = new ArrayList<>();
        for (User user : userSet) {
            for(User user1: userSet){
                UserUserRelationship userUserRelationship = new UserUserRelationship();
                userUserRelationship.setUser1(user);
                userUserRelationship.setUser2(user1);
                userUserRelationship.setGroup(SplitItGroup);
                userUserRelationships.add(userUserRelationship);
            }
        }
        return userUserRelationships;
    }

    private Set<User> fetchUserFromIds(List<Long> userIds) throws UserNotFoundException {
        return userIds.stream().map(userRepository::findById)
                .map(userOptional -> userOptional.orElseThrow(() -> new UserNotFoundException("No User found with the given id"))).collect(Collectors.toSet());
    }

    @Override
    public void removeMemberFromGroup(Long groupId, UserRequestDto user) {

    }

    @Override
    public GroupResponseDto getAllGroupsOfUser(UserRequestDto userRequestDto) {
        return null;
    }

    @Override
    public GroupResponseDto getGroupById(Long groupId) {
        return new GroupResponseDto(groupRepository.findById(groupId).get());
    }

    @Override
    public GroupResponseDto updateGroup(Long groupId, GroupRequestDto updatedGroupRequestDto) {
        SplitItGroup SplitItGroup = groupRepository.findById(groupId).get();
        if(updatedGroupRequestDto.getGroupName()!=null){
            SplitItGroup.setGroupName(updatedGroupRequestDto.getGroupName());
        }
        SplitItGroup = groupRepository.save(SplitItGroup);
        return new GroupResponseDto(SplitItGroup);
    }

    @Override
    @Transactional
    public void deleteGroup(Long groupId) {
        groupRepository.deleteById(groupId);
    }

    @Override
    public List<UserUserRelationship> getDebtsRelation(Long groupId) {
        return userUserRelationshipRepository.findByGroupId(groupId);
    }
}
