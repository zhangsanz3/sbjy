package org.jeecg.modules.finance.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JSONObject;

import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfApplyService;
import org.jeecg.modules.finance.service.ITfContractService;
import org.jeecg.modules.finance.service.ITfFinanceSettlementService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.service.ITfStandingBookService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

/**
 * @Description: 结算单
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="结算单")
@RestController
@RequestMapping("/finance/tfFinanceSettlement")
@Slf4j
public class TfFinanceSettlementController extends JeecgController<TfFinanceSettlement, ITfFinanceSettlementService> {
	@Autowired
	private ITfFinanceSettlementService tfFinanceSettlementService;
	@Autowired
	private IFinanceService financeService;
	@Autowired
	private ITfStandingBookService tfStandingBookService;
	@Autowired
	private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfApplyService tfApplyService;
	 
	 @Autowired
		private ITfContractService tfContractService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceSettlement
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "结算单-分页列表查询")
	@ApiOperation(value="结算单-分页列表查询", notes="结算单-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceSettlementList")
	public Result<?> queryPageList(TfFinanceSettlement tfFinanceSettlement,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceSettlement> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceSettlement, req.getParameterMap());
		
		Page<TfFinanceSettlement> page = new Page<TfFinanceSettlement>(pageNo, pageSize);
		queryWrapper.orderByDesc("tffs_company","create_time");
		IPage<TfFinanceSettlement> pageList = tfFinanceSettlementService.page(page, queryWrapper);
		return Result.ok(pageList);
	}

	/**
	 *   添加
	 *
	 * @param tfFinanceSettlement
	 * @return
	 */
	@AutoLog(value = "结算单-添加")
	@ApiOperation(value="结算单-添加", notes="结算单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceSettlement tfFinanceSettlement) {
		tfFinanceSettlement.setCurrentYear(LocalDate.now().getYear()+"");
		String num = financeService.getNumX("JS",tfFinanceSettlement.getTffsCompany(), tfFinanceSettlement.getTffsPname(), StringUtil.getMoreOne(lastNum(tfFinanceSettlement.getTffsCompany())));
		tfFinanceSettlement.setTffsNum(num);
		tfFinanceSettlement.setFlowkey(getFlowKey(tfFinanceSettlement));
		tfFinanceSettlement.setCodekey(getcodekey(tfFinanceSettlement));
		tfFinanceSettlementService.save(tfFinanceSettlement);
		if(Constants.IS_TEST){
			test(tfFinanceSettlement);
		}
		return Result.ok("添加成功！");
	}


	private void test(TfFinanceSettlement lf) {
		lf.setFlowstatus(Constants.FLOWABLE_PASS);
		tfFinanceSettlementService.updateById(lf);
		updatestatus(lf);
	}

	/**
	 *
	 * @param tfFinanceSettlement
	 * @return
	 */
	private String getcodekey(TfFinanceSettlement tfFinanceSettlement) {
		TfContract contract = financeService.getContractByNum(tfFinanceSettlement.getTffsContract());
		if(contract == null){
			return null;
		}
		return contract.getFlowkey();

	}

	private String lastNum(String companyId) {
		Map m = tfFinanceSettlementService.getMap(getnumwapper(companyId));
		if(m==null) {
			return "0";
		}else {
			return (String)m.get("num");
		}
	}


	private QueryWrapper getnumwapper(String company) {
		QueryWrapper<TfFinanceSettlement> wapper = new QueryWrapper<>();
		wapper.eq("tffs_company", company);
		wapper.eq("current_year", LocalDate.now().getYear());
		wapper.select("max(RIGHT(tffs_num, 6)) as num");
//		wapper.select("max(tffs_num) as num");
		return wapper;
	}

		/**
         *  流程处理
         *
         * @return
         */
	public Result<?> updatestatus(TfFinanceSettlement lf) {
		tfFinanceSettlementService.updateById(lf);
		lf =  tfFinanceSettlementService.getById(lf.getId());
		if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){//
			addAmountByBook(lf.getTffsContract());
			//出纳
//			financeService.addCashierTodo(lf.getTffsAmount(), lf.getBsncode(), lf.getTffsCompany(), lf.getTffsTitle(), lf.getTffsNum(),lf.getId());
			//提醒
			if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
				financeService.tipmsg(lf.getId(),lf.getTffsNum(),lf.getTffsTitle(),lf.getCreateBy(),lf.getBsncode(),null);
			}
		}
		return Result.ok("成功!");
	}


	/**
	 *  编辑
	 *
	 * @param tfFinanceSettlement
	 * @return
	 */
	@AutoLog(value = "结算单-编辑")
	@ApiOperation(value="结算单-编辑", notes="结算单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceSettlement tfFinanceSettlement) {
		tfFinanceSettlement.setFlowkey(getFlowKey(tfFinanceSettlement));
		tfFinanceSettlementService.updateById(tfFinanceSettlement);
		return Result.ok("编辑成功!");
	}



	private String getFlowKey(TfFinanceSettlement lf) {
		TfContract contract = financeService.getContractByNum(lf.getTffsContract());
		String result = "";
		String plan = "1";//1计划内
		if(contract!=null) {
				plan = contract.getTfaPlan();
		}else if(StringUtils.isNotEmpty(lf.getTffsApplynum())) {
			TfApply app = financeService.getApplyByNum(lf.getTffsApplynum());
			if(app!=null) {
				plan = app.getTfaPlan();
			}
		}
		if(plan.equals("0")) {
			result = "settlementoutplan";
			return result.toLowerCase();
		}
		
		if(StringUtil.isNotEmpty(contract.getTfcApplynum())){
			TfApply apply = financeService.getApplyByNum(contract.getTfcApplynum());
			String code = financeService.getApplyOneType(apply.getTfaApplytype());
			String flowkey = financeService.companyShortName(lf.getTffsCompany()) + Constants.SETTLEMENT + code;
			return flowkey.toLowerCase();
		}
		String code = financeService.getNoApplyContractCode(lf.getTffsContract());
		//默认
		String flowkey = financeService.companyShortName(lf.getTffsCompany()) + Constants.SETTLEMENT + code;
		return flowkey.toLowerCase();
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "结算单-通过id删除")
	@ApiOperation(value="结算单-通过id删除", notes="结算单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceSettlementService.removeById(id);
		return Result.ok("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "结算单-批量删除")
	@ApiOperation(value="结算单-批量删除", notes="结算单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceSettlementService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "结算单-通过id查询")
	@ApiOperation(value="结算单-通过id查询", notes="结算单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceSettlement tfFinanceSettlement = tfFinanceSettlementService.getById(id);
		if(tfFinanceSettlement==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceSettlement);
	}


	@AutoLog(value = "通过合同编号查询合同单,并校验是否存在该合同编号")
	@ApiOperation(value="通过合同编号查询合同单,并校验是否存在该合同编号", notes="通过合同编号查询合同单,并校验是否存在该合同编号")
	@GetMapping(value = "/queryContractByNum")
	public Result<?> queryContractByNum(@RequestParam(name="num",required=true) String num) {
		QueryWrapper<TfFinanceSettlement> wapper = new QueryWrapper<>();
		wapper.eq("tffs_contract", num);
		int count = tfFinanceSettlementService.count(wapper);
		TfContract contract = financeService.getContractByNum(num);
		if(contract==null) {
			return Result.error("未找到合同单据数据");
		}

		if(count > 0){
			if(contract.getTfcAmount().compareTo(BigDecimal.ZERO) > 0 ){
				Result res = Result.ok(contract);
				res.setMessage("该合同已经结算");
				return res;
			}
		}
		return Result.ok(contract);
	}

	@AutoLog(value = "合同编号/请示编号查询->结算金额")
	@ApiOperation(value="合同编号/请示编号查询->结算金额", notes="合同编号/请示编号查询->结算金额")
	@GetMapping(value = "/gettamount")
	public Result<?> gettamount(@RequestParam(name="contractnum",required=false) String contractnum,
								@RequestParam(name="applynum",required=false) String applynum) {
		return Result.ok(financeService.getStatement(contractnum,applynum));
	}

	public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		Map<String, Object> map = new HashMap<String, Object>();
		String company = req.getParameter("company");
		List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		for (Map<String, Object> map2 : maps) {
			map.put((String)map2.get("roleCode"), map2.get("userName"));
		}
		String id = req.getParameter("id");
		TfFinanceSettlement tfFinanceSettlement = tfFinanceSettlementService.getById(id);
		
		//map.put("gbmfzr", financeService.getgbmfzr(null));
		map.put("plan", financeService.getContractByNum(tfFinanceSettlement.getTffsContract()).getTfaPlan());
		map.put("headline", tfFinanceSettlement.getTffsTitle());
		map.put("projectname",tfFinanceSettlement.getTffsPname());//项目名称
		map.put("company",tfFinanceSettlement.getTffsCompany());//公司名称
		map.put("money",tfFinanceSettlement.getTffsSamount());//结算金额
		return map;
	}
	public Object getConfirmDetail(HttpServletRequest req,String id) {
		TfFinanceSettlement lf = tfFinanceSettlementService.getById(id);
		return lf;
	}
	public Result<?> callback(HttpServletRequest req,String id) {
		TfFinanceSettlement lf = tfFinanceSettlementService.getById(id);
		lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		tfFinanceSettlementService.saveOrUpdate(lf);
		System.out.println("===================leaveflow====callback======================");
		return Result.ok();
	}

	/**
	 * 审批前
	 * @param req
	 * @param data
	 * @param id
	 * @param entity
	 */
	public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		String flowid = (String) data.get("flowid");
		String status = (String) data.get("status");
		TfFinanceSettlement lf = tfFinanceSettlementService.getById(id);
		lf.setFlowid(flowid);
		lf.setFlowstatus(status);
		tfFinanceSettlementService.saveOrUpdate(lf);
	}

	/**
	 * 审批完成
	 * @param id
	 */
//	public String getApplyMapOver(String id) {
//		TfFinanceSettlement lf = tfFinanceSettlementService.getById(id);
//		updatestatus(lf);
//		if(lf.equals(Constants.FLOWABLE_PASS)){//
//			addAmountByBook(lf.getTffsContract(), lf);
//		}
//		return "success";
//	}

	/**
	 * 审批完成录入合同台账
	 */
	private void addAmountByBook(String contractnum){
		QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
		wrapper.eq("tfsb_cnum",contractnum);
		tfStandingBookService.getOne(wrapper);
		TfStandingBook book = tfStandingBookService.getOne(wrapper);
		wrapper.setEntity(book);
		book.setTfsbSamount(financeService.getStatement(contractnum,null));
		tfStandingBookService.updateById(book);
	}


	/**
	 * 导出excel
	 *
	 * @param request
	 * @param tfFinanceSettlement
	 */
	@RequestMapping(value = "/exportXls")
	public ModelAndView exportXls(HttpServletRequest request, TfFinanceSettlement tfFinanceSettlement) {
		return super.exportXls(request, tfFinanceSettlement, TfFinanceSettlement.class, "结算单");
	}

	/**
	 * 通过excel导入数据
	 *
	 * @param request
	 * @param response
	 * @return
	 */
	@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
	public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
		return super.importExcel(request, response, TfFinanceSettlement.class);
	}

}
