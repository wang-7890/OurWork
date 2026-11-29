package com.spring.teamwork.Service;

import com.spring.teamwork.model.DTO.ContractCreateRequest;
import com.spring.teamwork.model.DTO.ProofRequest;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.AcceptInviteVO;
import com.spring.teamwork.model.VO.ContractDetailVO;
import com.spring.teamwork.model.VO.ContractListVO;
import com.spring.teamwork.model.VO.WitnessInvitePreviewVO;
import com.spring.teamwork.model.VO.WitnessInviteVO;

public interface ContractService {
    Result<ContractDetailVO> create(ContractCreateRequest request, Long userId);

    Result<PageVO<ContractListVO>> getMyContract(ContractStatus status, Integer page, Integer size, Long userId);

    Result<ContractDetailVO> getContractDetail(Integer contractId, Long userId);

    Result<WitnessInviteVO> createInviteUrl(Integer contractId, Long userId);

    Result<AcceptInviteVO> accept(String inviteCode, Long userId);

    /** 见证邀请预览（接受页加载用）：按邀请码返回合约摘要与当前用户相关标记 */
    Result<WitnessInvitePreviewVO> previewInvite(String inviteCode, Long userId);

    Result<ContractDetailVO.ProofVO> submitProof(Long contractId, ProofRequest request, Long userId);
}
