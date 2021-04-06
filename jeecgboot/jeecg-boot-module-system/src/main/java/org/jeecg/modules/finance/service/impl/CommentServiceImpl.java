package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.mapper.ActRuTaskMapper;
import org.jeecg.modules.finance.mapper.CommentMapper;
import org.jeecg.modules.finance.mapper.TfTravelStayMapper;
import org.jeecg.modules.finance.service.ActRuTaskService;
import org.jeecg.modules.finance.service.ICommentService;
import org.jeecg.modules.finance.service.ITfTravelStayService;
import org.jeecg.modules.flow.entity.ActRuTaskEntity;
import org.jeecg.modules.flow.entity.CommentEntity;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 住宿
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, CommentEntity> implements ICommentService {
	
}
