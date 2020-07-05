package org.jeecg.modules.attachment.service.impl;

import org.jeecg.common.attachment.entity.Attachment;
import org.jeecg.modules.attachment.mapper.AttachmentMapper;
import org.jeecg.modules.attachment.service.IAttachmentService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 附件表
 * @Author: jeecg-boot
 * @Date:   2020-05-27
 * @Version: V1.0
 */
@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements IAttachmentService {

}
