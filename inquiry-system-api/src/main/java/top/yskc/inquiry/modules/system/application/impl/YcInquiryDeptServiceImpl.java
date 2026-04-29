package top.yskc.inquiry.modules.system.application.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import top.yskc.inquiry.modules.system.application.service.IYcInquiryDeptService;
import top.yskc.inquiry.modules.system.domain.entity.YcInquiryDept;
import top.yskc.inquiry.modules.system.infrastructure.mapper.YcInquiryDeptMapper;

/**
 * 部门 Service 实现
 */
@Service
public class YcInquiryDeptServiceImpl extends ServiceImpl<YcInquiryDeptMapper, YcInquiryDept> implements IYcInquiryDeptService {
}
