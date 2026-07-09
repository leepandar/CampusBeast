package com.campusbeast.classs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.classs.entity.Group;
import com.campusbeast.classs.entity.GroupMember;

import java.util.List;

public interface GroupService extends IService<Group> {

    List<Group> getGroupsByClassId(Long classId);

    List<GroupMember> getMembersByGroupId(Long groupId);

    void addMember(Long groupId, Long studentId);

    void removeMember(Long groupId, Long studentId);

}
