package com.spring.teamwork.Service;

import com.spring.teamwork.model.DTO.AdminAuditRequest;
import com.spring.teamwork.model.Enum.ContractAuditStatus;
import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminAuditVO;

/** 管理员：广场内容审核 */
public interface ContentAuditService {

    PageVO<AdminAuditVO.ContractItem> pageCandidates(Integer page, Integer size,
                                                     ContractAuditStatus auditStatus,
                                                     ContractStatus status,
                                                     ContractCategory category,
                                                     String keyword);

    PageVO<AdminAuditVO.Record> pageRecords(Integer page, Integer size, Long contractId);

    void audit(Long contractId, AdminAuditRequest req, Long adminId);
}
