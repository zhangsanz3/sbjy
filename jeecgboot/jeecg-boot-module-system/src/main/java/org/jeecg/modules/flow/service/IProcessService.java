package org.jeecg.modules.flow.service;

import javax.servlet.http.HttpServletRequest;

import org.jeecg.modules.flow.entity.FlowInterface;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 工作流接口
 * @Author: jeecg-boot
 * @Date:   2020-05-19
 * @Version: V1.0
 */
public interface IProcessService extends IService<FlowInterface> {


	String doStart(HttpServletRequest request, FlowInterface flowInterface);

	void callback(HttpServletRequest request);

}
