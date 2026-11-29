package com.spring.teamwork.Service;

import com.spring.teamwork.model.DTO.AdminAuditRequest;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminAuditVO;

/** 管理员：虚假履约核查 */
public interface FakeProofAuditService {

    PageVO<AdminAuditVO.ContractItem> pageCandidates(Integer page, Integer size);

    PageVO<AdminAuditVO.Record> pageRecords(Integer page, Integer size, Long contractId);

    void audit(Long contractId, AdminAuditRequest req, Long adminId);
}
