package com.campusbeast.classs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.classs.entity.Group;
import com.campusbeast.classs.entity.GroupMember;
import com.campusbeast.classs.mapper.GroupMapper;
import com.campusbeast.classs.mapper.GroupMemberMapper;
import com.campusbeast.classs.service.GroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements GroupService {

    private final GroupMemberMapper groupMemberMapper;

    public GroupServiceImpl(GroupMemberMapper groupMemberMapper) {
        this.groupMemberMapper = groupMemberMapper;
    }

    @Override
    public List<Group> getGroupsByClassId(Long classId) {
        LambdaQueryWrapper<Group> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Group::getClassId, classId);
        return list(wrapper);
    }

    @Override
    public List<GroupMember> getMembersByGroupId(Long groupId) {
        LambdaQueryWrapper<GroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupMember::getGroupId, groupId);
        return groupMemberMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMember(Long groupId, Long studentId) {
        GroupMember member = new GroupMember();
        member.setGroupId(groupId);
        member.setStudentId(studentId);
        groupMemberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long groupId, Long studentId) {
        LambdaQueryWrapper<GroupMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupMember::getGroupId, groupId)
                .eq(GroupMember::getStudentId, studentId);
        groupMemberMapper.delete(wrapper);
    }

}
