package org.jeecg.modules.flow.service.impl;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.ReflectHelper;
import org.jeecg.common.util.UUIDGenerator;
import org.jeecg.modules.finance.service.ActRuTaskService;
import org.jeecg.modules.finance.service.ICommentService;
import org.jeecg.modules.flow.entity.ActRuTaskEntity;
import org.jeecg.modules.flow.entity.CommentEntity;
import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.flow.mapper.FlowInterfaceMapper;
import org.jeecg.modules.flow.service.IFlowInterfaceService;
import org.jeecg.modules.flow.service.IProcessService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.entity.SysCheckRule;
import org.jeecg.modules.system.entity.SysPermission;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.HttpUtil;
import org.jeecg.modules.system.util.JsonUtils;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.core.util.ApplicationContextUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import net.sf.json.JSONObject;

/**
 * @Description: 工作流接口
 * @Author: jeecg-boot
 * @Date:   2020-05-19
 * @Version: V1.0
 */
@Service
public class ProcessServiceImpl extends ServiceImpl<FlowInterfaceMapper, FlowInterface> implements IProcessService {
	@Autowired
	private IFlowInterfaceService flowInterfaceService;
	private static final Logger logger = LoggerFactory.getLogger(ProcessServiceImpl.class);
	@Autowired
	private IFlowPositionUserService flowPositionUserService;
	@Autowired
	private ISysUserService sysUserService;
	@Autowired
	private ActRuTaskService actRuTaskService;
	@Autowired
	private ICommentService commentService;
	
	
	@Transactional
	@Override
    public String doStart(HttpServletRequest request, FlowInterface flowInterface) {
		String id = request.getParameter("id");
		String processKey = request.getParameter("processKey");
		String bsncode = request.getParameter("bsncode");
		String company = request.getParameter("company");//根据公司id查找流程人员
		String jingban = request.getParameter("jingban");//经办部门id
		String zhuban = request.getParameter("zhuban");//预算所属部门id
		String flowstatus = request.getParameter("status");//制单状态  7单点打回
		String flowid = request.getParameter("flowid");//制单状态  7单点打回
		String message = "发起成功";
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			if(processKey.indexOf("settlement")!=-1&&processKey.indexOf("settlement")!=0&&processKey.indexOf("settlementgc")==-1) {
				int xs = processKey.indexOf("settlement");//销售类/管理类去掉类型
				processKey = processKey.substring(0,xs+12);
			}
			if(flowstatus!=null && flowstatus.equals("7")) {
				//修改单子状态
				//重启任务
				//添加comment
				net.sf.json.JSONObject data =  new JSONObject();
				data.put("flowid",flowid);
				data.put("status",Constants.FLOWABLE_RUNNING);
				FlowInterface flowInterface2 = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, processKey).eq(FlowInterface::getBsnCode, bsncode));
				
				AfterMethod(flowInterface, request, data,id, flowInterface2.getProcessEntity());//修改制单状态
				ActRuTaskEntity task =  actRuTaskService.getOne(new LambdaQueryWrapper<ActRuTaskEntity>().eq(ActRuTaskEntity::getProcInstId, flowid).eq(ActRuTaskEntity::getSuspensionState, 2));			
				task.setSuspensionState(1);
				task.setCreateTime(new Date());
				actRuTaskService.saveOrUpdate(task);
				CommentEntity comment = new CommentEntity();
				comment.setUserId_(JwtUtil.getUserNameByToken(request));
				comment.setMessage_("8");
				comment.setFullMsg_("已修改，请继续审批");
				comment.setTime_(new Date());
				comment.setType_("单点打回后重新提交");
				comment.setProcInstId_(task.getProcInstId());
				comment.setId(UUIDGenerator.generate());
				commentService.save(comment);
				
				return message;
			}
			/**
			 * 取流程人员，可自定义
			 * */
			if(StringUtil.isNotEmpty(company)) {
				List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
				for (Map<String, Object> map2 : maps) {
					String code = (String)map2.get("roleCode");
					if(StringUtil.isNotEmpty(code)) {
						if(code.equals("gcbgcs")) {
							map.put("gcs", map2.get("userName"));
						}
						if(code.equals("yxjl")) {
							map.put("yxbjl", map2.get("userName"));
						}
					}
					map.put(code, map2.get("userName"));
				}
			}
			if(StringUtil.isNotEmpty(jingban)) {//经办部门负责人
				String jbbmfzr = "";
				List<SysUser> users =  sysUserService.list(new LambdaQueryWrapper<SysUser>().like(SysUser::getDepartIds, jingban));
				if(users!=null&&users.size()>0) {
					jbbmfzr = users.get(0).getUsername();
				}
				map.put("gbmfzr", jbbmfzr);
			}
			if(StringUtil.isNotEmpty(zhuban)) {//主管部门负责人
				String zgbufzr = "";
				List<SysUser> users =  sysUserService.list(new LambdaQueryWrapper<SysUser>().like(SysUser::getDepartIds, zhuban));
				if(users!=null&&users.size()>0) {
					zgbufzr = users.get(0).getUsername();
				}
				map.put("zgbufzr", zgbufzr);
			}
			/**
			 * 处理不同ProcessKey的业务
			 */
			map.putAll(StartMethod(flowInterface, request, map));
			String headline = (String) map.get("headline");
			if (StringUtils.isEmpty(headline) || headline.equals("null")) {
				map.put("headline", flowInterface.getKeyDescribe());
			}
			map.put("bsncode", bsncode);
			
			map.put("processKey", processKey);
			map.put("company", company);
			map.put("status", Constants.FLOWABLE_PASS);
			map.put("processFormkey", flowInterface.getProcessEntity() + "_" + id);
			
			/**
			 * BrforMethod(处理私有的业务);
			 */
			BrforMethod(flowInterface, request);
//			if (beformsg == null) {
//				logger.info("走工作流之前的方法处理异常,业务异常" + processKey);
//				throw new RuntimeException(CommUtils.getMsg("p90521"));
//			}
			
			//sameValueRemove(map,request);
			/**
			 * 处理启动
			 */
			FlowInterface doStartTnterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "doStart"));
			String result = HttpUtil.getData(request, JsonUtils.toJson(map), doStartTnterface);
			request.setAttribute("result", result);
			JSONObject data = JSONObject.fromObject(result);
			String status = (String) data.get("respCode");
			if (!status.equals("0")) {
				message = "发起失败";
				throw new RuntimeException("发起失败");
			}
			data = JSONObject.fromObject(data.get("data"));
			/**
			 * 执行工作完成后的方法,修改实体processid 和 flowstatus
			 * 
			 */
			AfterMethod(flowInterface, request, data,id, flowInterface.getProcessEntity());
			/**
			 * 处理启动后的流程,给这个流程实体类设置flowid,flowstatus
			 * 
			 */
			//OptFlowStatus_Id(id, flowInterface.getProcessEntity(), data);
			/**
			 * 发送待审
			 */
//			String username = data.get("username").toString();
//			pushMsg(bsncode, username, data);
			//data.put("bid", id);//业务ID
		} catch (Exception e) {
			e.printStackTrace();
			message = e.getMessage();
			throw new RuntimeException(message);
		}
		return message;
    }


	private void sameValueRemove(Map<String, Object> map,HttpServletRequest req) {
		Iterator<Object> ite = map.values().iterator();
		ArrayList StringList = new ArrayList(); 
		while(ite.hasNext()){
			Object item =  ite.next();
			if(item instanceof String) {
				StringList.add((String)item);
			}
		}
		String starter = JwtUtil.getUserNameByToken(req);
		for(Map.Entry<String, Object> entry : map.entrySet()){
		    String mapKey = entry.getKey();
		    Object mapValue = entry.getValue();
		    
		    if(mapValue instanceof String) {
		    	int first = StringList.indexOf(mapValue);
		    	int last = StringList.lastIndexOf(mapValue);
		    	
		    	if(first!=-1 && first!=last) {//判断两个值，如果都存在，把第一个置空，依次类推
		    		entry.setValue(null);
		    		StringList.set(first, null);
		    	}
		    	
		    	if(first!=-1) {//starter全部移除
		    		String val = (String) mapValue;
		    		if(val.equals(starter)) {
		    			entry.setValue(null);
		    		}
		    	}
		    }
		}
	}
	

	/**
	 * 执行工作流程之前的方法
	 * 
	 * @param flowableInterface
	 * @param request
	 * @return
	 */
	private String BrforMethod(FlowInterface flowableInterface, HttpServletRequest request) {
		String msg = "成功";
		String BrforMethod = flowableInterface.getStartingMethod() + "Befor";
		Object obj = ApplicationContextUtil.getContext().getBean(flowableInterface.getStartingClass());
		Method m = null;
		try {
			m = obj.getClass().getDeclaredMethod(BrforMethod, HttpServletRequest.class);
			msg = (String) m.invoke(obj, request);
		} catch (NoSuchMethodException e) {
			logger.info("无执行方法" + e.getMessage());
		} catch (Exception e) {
			msg = e.getCause().getMessage();
			logger.info("反射=>invoke==>失败" + msg);
			throw new RuntimeException(msg);
		}
		return msg;
	}

	/**
	 * 执行完成工作流之后的方法
	 * 
	 * @param flowableInterface
	 * @param request
	 * @param data
	 */
	private void AfterMethod(FlowInterface flowableInterface, HttpServletRequest request, JSONObject data,String id,String entity) {
		String AfterMethod = flowableInterface.getStartingMethod() + "After";
		Object obj = ApplicationContextUtil.getContext().getBean(flowableInterface.getStartingClass());
		Method m = null;
		try {
			data.replace("status", Constants.FLOWABLE_RUNNING);
			m = obj.getClass().getDeclaredMethod(AfterMethod, HttpServletRequest.class, JSONObject.class,String.class,String.class);
			m.invoke(obj, request, data,id,entity);
		} catch (NoSuchMethodException e) {
			logger.info("无执行方法" + e.getMessage());
		} catch (Exception e) {
			logger.info("反射=>invoke==>失败" + e.getMessage());
		}

	}
	/**
	 * 调用私有的业务方法
	 * 
	 * @param flowableInterface
	 * @param request
	 * @param map
	 * @return
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Map<String, Object> StartMethod(FlowInterface flowableInterface, HttpServletRequest request,
			Map<String, Object> map) {
		String beforMethod = flowableInterface.getStartingMethod() + "Start";
		Map<String, Object> beforMap = new HashMap<String, Object>();
		try {
			// 调用方法
			Object obj = ApplicationContextUtil.getContext().getBean(flowableInterface.getStartingClass());
			Method m = obj.getClass().getDeclaredMethod(beforMethod, HttpServletRequest.class);
			beforMap = (Map) m.invoke(obj, request);
		} catch (NoSuchMethodException e) {
			logger.info("无执行方法" + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("==================没有方法可以调用==========");
			throw new RuntimeException("单据数据异常,发起失败,请核对单子后发起");
		}
		map.putAll(beforMap);
		return map;
	}

	@Transactional
	@Override
	public void callback(HttpServletRequest request) {
		// TODO Auto-generated method stub
		try {
			String flowid = (String) request.getParameter("flowid");
			String bsncode  = (String)request.getParameter("bsncode");
			if(StringUtils.isEmpty(flowid)) {
				Result.error("无流程ID");
			}
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("flowid", flowid);
			Result  o = (Result)callbackMethod(request);
			if(o.isSuccess()){
				FlowInterface flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, "callback"));//.eq( FlowInterface::getBsnCode, bsncode));
				if(flowInterface==null) {
					Result.error("未找到接口");
				}
				String result = HttpUtil.getData(request, JsonUtils.toJson(map), flowInterface);
				JSONObject data = JSONObject.fromObject(result);
				String status = (String) data.get("respCode");
				if (!status.equals("0")) {
					Result.error("审批失败，请联系管理员");
					throw new RuntimeException(o.getMessage());
				}else {
					
				}
			}else {
				logger.info("==================撤销异常==========");
				throw new RuntimeException(o.getMessage());
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			logger.info("==================撤销异常==========");
			throw new RuntimeException(e.getMessage());
		}
		
	}
	
	public  Object callbackMethod(HttpServletRequest request) {
		String beanname = request.getParameter("bean");
		if(beanname.indexOf("settlement")!=-1&&beanname.indexOf("settlement")!=0&&beanname.indexOf("settlementgc")==-1) {
			int xs = beanname.indexOf("settlement");//销售类/管理类去掉类型
			beanname = beanname.substring(0,xs+12);
			System.out.println("------------------"+beanname);
		}
		
		String bsncode = request.getParameter("bsncode");
		FlowInterface flowInterface = new FlowInterface();
		if(bsncode!=null&& !bsncode.equalsIgnoreCase("") && (bsncode.equalsIgnoreCase("reimbursement") || bsncode.equalsIgnoreCase("loan"))){
			flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, beanname).eq(FlowInterface::getBsnCode, bsncode));
		}else {
			flowInterface = flowInterfaceService.getOne(new LambdaQueryWrapper<FlowInterface>().eq(FlowInterface::getProcessKey, beanname));
		}
		if(flowInterface==null) {
			return  Result.error("未找到接口");
		}
		String id = request.getParameter("id");
		Object obj = ApplicationContextUtil.getContext().getBean(flowInterface.getStartingClass());
		Object result = null;
		Method m = null;
		try {
			m = obj.getClass().getDeclaredMethod("callback", HttpServletRequest.class,String.class);
			result = (Object) m.invoke(obj, request,id);
		}catch (NoSuchMethodException e) {
			String edit = "updatestatus";
			Object cloneObj = null;
			try {
				Class obj2 = Class.forName(flowInterface.getProcessEntity());
				cloneObj = obj2.newInstance();
				ReflectHelper reflectHelper = new ReflectHelper(cloneObj);
				reflectHelper.setMethodValue("id", id);
				reflectHelper.setMethodValue("flowstatus", Constants.FLOWABLE_CALLBACK);
				m = obj.getClass().getDeclaredMethod(edit, obj2);
				Result r = (Result)m.invoke(obj, cloneObj);
			} catch (Exception em) {
				em.printStackTrace();
				throw new RuntimeException(em);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return  result;
	
	}
}
