package com.spring.teamwork.Service;

import com.spring.teamwork.model.DTO.DisputeCreateRequest;
import com.spring.teamwork.model.DTO.DisputeHandleRequest;
import com.spring.teamwork.model.Enum.TicketStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.DisputeVO;

/** 管理员：争议仲裁工单 */
public interface DisputeService {

    PageVO<DisputeVO.Item> page(Integer page, Integer size, TicketStatus status, Long contractId);

    DisputeVO.Detail getDetail(Long id);

    DisputeVO.Detail create(Long adminId, DisputeCreateRequest req);

    DisputeVO.Detail handle(Long id, DisputeHandleRequest req, Long adminId);

    void close(Long id, Long adminId);
}
