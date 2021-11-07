package org.jeecg.modules.finance.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.text.Bidi;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.sun.org.apache.bcel.internal.generic.RETURN;
import net.sf.json.JSONObject;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.BigDecimalUtil;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.vo.LoginUser;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.vo.TfFinanceReportPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 产值上报
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="产值上报")
@RestController
@RequestMapping("/finance/tfFinanceReport")
@Slf4j
public class TfFinanceReportController {
	@Autowired
	private ITfFinanceReportService tfFinanceReportService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 @Autowired
	 private ITfContractService tfContractService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private IFinanceService financeService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceReport
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "产值上报-分页列表查询")
	@ApiOperation(value="产值上报-分页列表查询", notes="产值上报-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceReportList")
	public Result<?> queryPageList(TfFinanceReport tfFinanceReport,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceReport> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceReport, req.getParameterMap());
		
		Page<TfFinanceReport> page = new Page<TfFinanceReport>(pageNo, pageSize);
		queryWrapper.orderByDesc("company","create_time");
		IPage<TfFinanceReport> pageList = tfFinanceReportService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceReportPage
	 * @return
	 */
	@AutoLog(value = "产值上报-添加")
	@ApiOperation(value="产值上报-添加", notes="产值上报-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceReportPage tfFinanceReportPage) {
		tfFinanceReportPage.setCurrentYear(LocalDate.now().getYear()+"");
		TfFinanceReport tfFinanceReport = new TfFinanceReport();
		BeanUtils.copyProperties(tfFinanceReportPage, tfFinanceReport);
		tfFinanceReport.setFlowkey((financeService.companyShortName(tfFinanceReport.getCompany())+Constants.VALREPORT).toLowerCase());
		tfFinanceReport.setTffrNum(getnum(tfFinanceReport.getCompany()));
		tfFinanceReportService.saveMain(tfFinanceReport, tfFinanceReportPage.getTfCostobjectList());
		if(Constants.IS_TEST){
			test(tfFinanceReport);
		}
		return Result.ok("添加成功！");
	}

	 private void test(TfFinanceReport tf) {
		tf.setFlowstatus("2");
		tfFinanceReportService.updateById(tf);
		updatestatus(tf);
	 }


	 private String getnum(String companyid){
		String month = DateUtils.getMonth() +"";
		if(month.length() == 1){
			month = "0" + month;
		}
		return financeService.companyShortName(companyid) + "-" + DateUtils.getYear() + "-" + month + "-" + StringUtil.getMoreOne(lastNum(companyid));

	}
	 private String lastNum(String companyId) {
		 Map m = tfFinanceReportService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }
	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfFinanceReport> wapper = new QueryWrapper<>();
		 wapper.eq("company",company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tffr_num, 6)) as num");
//		 wapper.select("max(tffr_num) as num");
		 return wapper;
	 }
	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfFinanceReport lf) {
		 tfFinanceReportService.updateById(lf);
		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			lf = tfFinanceReportService.getById(lf.getId());
			 addAmountByBook(lf);
			 //出纳
			 List<TfCostobject> costlist = getcostlist(lf);
			 BigDecimal allamount = getcostall(costlist);
//			 financeService.addCashierTodo(BigDecimal.ZERO, lf.getBsncode(), lf.getCompany(), lf.getTffrTitle(), lf.getTffrNum(),lf.getId());
			 //提醒
			 financeService.tipmsg(lf.getId(),lf.getTffrNum(),lf.getTffrTitle(),lf.getCreateBy(),lf.getBsncode(),null);
		 }
		 return Result.ok("成功!");
	 }


	 private BigDecimal getcostall(List<TfCostobject> costlist) {
	 	BigDecimal all = BigDecimal.ZERO;
		 for ( TfCostobject costobj : costlist) {
			 all = BigDecimalUtil.safeAdd(all,costobj.getTfcoCumulativeval());
		 }
	 	return all;
	 }

	 /**
	 *  编辑
	 *
	 * @param tfFinanceReportPage
	 * @return
	 */
	@AutoLog(value = "产值上报-编辑")
	@ApiOperation(value="产值上报-编辑", notes="产值上报-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceReportPage tfFinanceReportPage) {
		TfFinanceReport tfFinanceReport = new TfFinanceReport();
		BeanUtils.copyProperties(tfFinanceReportPage, tfFinanceReport);
		TfFinanceReport tfFinanceReportEntity = tfFinanceReportService.getById(tfFinanceReport.getId());
		if(tfFinanceReportEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfFinanceReport.setFlowkey((financeService.companyShortName(tfFinanceReport.getCompany())+Constants.VALREPORT).toLowerCase());
		tfFinanceReportService.updateMain(tfFinanceReport, tfFinanceReportPage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}




	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "产值上报-通过id删除")
	@ApiOperation(value="产值上报-通过id删除", notes="产值上报-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceReportService.delMain(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "产值上报-批量删除")
	@ApiOperation(value="产值上报-批量删除", notes="产值上报-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceReportService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "产值上报-通过id查询")
	@ApiOperation(value="产值上报-通过id查询", notes="产值上报-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceReport tfFinanceReport = tfFinanceReportService.getById(id);
		if(tfFinanceReport==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceReport);

	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "成本对象通过主表ID查询")
	@ApiOperation(value="成本对象主表ID查询", notes="成本对象-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}


	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfFinanceReport tfFinanceReport = tfFinanceReportService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", tfFinanceReport.getTffrTitle());
		 map.put("projectname",tfFinanceReport.getProjectname());//项目名称
		 map.put("company",tfFinanceReport.getCompany());//公司名称
		 map.put("money",submoney(tfFinanceReport));//假上报产值金额
		 return map;
	 }

	 private BigDecimal submoney(TfFinanceReport tfFinanceReport) {
		List<TfCostobject>  li = tfCostobjectService.selectByMainId(tfFinanceReport.getId());
		BigDecimal result = BigDecimal.ZERO;
		 for (TfCostobject tfCostobject : li) {
			 result = BigDecimalUtil.safeAdd(result, tfCostobject.getTfcoMrepval());
		 }
		return result;
	 }

	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfFinanceReport lf = tfFinanceReportService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceReportService.saveOrUpdate(lf);
		 //录入流水表

		 List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		 for (TfCostobject costobj : tfCostobjectList) {
		 	TfContract contract = financeService.getContractByNum(costobj.getTfcoContractnum());
			String applynum = null;
		 	if(!StringUtil.isNotEmpty(contract)){
				applynum = contract.getTfcApplynum();
			 }
//		 	financeService.addFlowing(costobj.getTfcoMpval().negate(),Constants.VALREPORT,costobj.getId(),costobj.getTfcoComapny(), applynum,costobj.getTfcoContractnum(), lf.getCreateBy());
		 }
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfFinanceReport lf = tfFinanceReportService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfFinanceReportService.saveOrUpdate(lf);
		 System.out.println("===================leaveflow====callback======================");
		 return Result.ok();
	 }
	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfFinanceReport lf = tfFinanceReportService.getById(id);
//		 if(lf.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
//			 addAmountByBook(lf.getTffrContract(),lf);
//		 }
//		 String url = "/finance/tfNuclearAccounts/queryById?id="+id;//单据信息
//	 }

	 /***
	  * 添加产值上报
	  * @param tfFinanceReport
	  */
	 private void addAmountByBook(TfFinanceReport tfFinanceReport){
		 List<TfCostobject> costlist = getcostlist(tfFinanceReport);
		 for (TfCostobject costentity: costlist) {
			 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
			 wrapper.eq("tfsb_cnum", costentity.getTfcoContractnum());
			 TfStandingBook book = tfStandingBookService.getOne(wrapper);
			 //获取合同单
			 TfContract contract = financeService.getContractByNum(costentity.getTfcoContractnum());
			 //计算合同台账的产值
			 BigDecimal oval = financeService.getcostobj(costentity.getTfcoContractnum());
			 book.setTfsbOval(oval);
			 tfStandingBookService.updateById(book);
			 /**
			  * 子表
			  */
			 //获取单项成本对象的已付
			 BigDecimal decilmal = financeService.getPaidByContractNumAndCostObj(contract.getTfcProjectnum(), costentity.getTfcoName());
			 List<TfCostobject> contractObjList = tfCostobjectService.selectByMainId(contract.getId());
			 TfCostobject costboot = financeService.setBookCost(costentity,contractObjList,contract,tfFinanceReport.getId(),decilmal,Constants.VALREPORT);
			 costboot.setTfcoInfotypeid(book.getId());
			 costboot.setTfcoPaytime(new Date());
			 tfCostobjectService.save(costboot);
		 }
	 }

	 /**
	  * 某合同单号的 某成本对象的 累计的 本月审核产值
	  * @param contractnum
	  * @param tfcoName
	  * @return
	  */
	 private BigDecimal getReportCostAmount(String contractnum, String tfcoName) {
		 List<TfCostobject>  costlist = financeService.queryCostByCostAndContractNum(contractnum,tfcoName);
		 BigDecimal decimal = BigDecimal.ZERO;
		 for (TfCostobject  cost : costlist) {
			 decimal = BigDecimalUtil.safeAdd(decimal,cost.getTfcoMpval());
		 }
		 return decimal;
	 }

	 private List<TfCostobject> getcostlist(TfFinanceReport tfFinanceReport) {
		 QueryWrapper<TfCostobject> wrapper = new QueryWrapper<TfCostobject>();
		 wrapper.eq("tfco_infotypeid",tfFinanceReport.getId());
		 return tfCostobjectService.list(wrapper);
	 }

	 @AutoLog(value = "获取某个成本对象的数据")
	 @ApiOperation(value="获取某个成本对象的数据", notes="获取某个成本对象的数据")
	 @GetMapping(value = "/queryCostByCostObj")
	 public Result<?> queryCostByCostObj(@RequestParam(name="contractnum",required=true) String contractnum, @RequestParam(name="costObj",required=true) String costObj) {
		 List<TfCostobject>  costlist = financeService.queryCostByCostAndContractNum(contractnum, costObj);
		 BigDecimal tfcoMrepval = BigDecimal.ZERO; //本月审核产值
		 BigDecimal tfcoMpval = BigDecimal.ZERO; //本月上报产值
		 for (TfCostobject costobj :  costlist) {
			 tfcoMrepval = BigDecimalUtil.safeAdd(tfcoMrepval,costobj.getTfcoMpval());
			 tfcoMpval = BigDecimalUtil.safeAdd(tfcoMpval,costobj.getTfcoMrepval());
		 }
		 Map<String,String> map = new HashMap<>();
		 map.put("tfcoMrepval",tfcoMrepval.toString());
		 map.put("tfcoMpval",tfcoMpval.toString());
		 return Result.ok(map);
	 }


	 /**
	  * 获取未付金额
	  * @param contract
	  * @return
	  */
	 private BigDecimal getContractUpayAmount(TfContract contract, String applynum){
	 	 String contractnum = contract.getTfcProjectnum();
		 BigDecimal alreadyAmount = financeService.getPaidByContractNum(contractnum);
		 //结算单
		 QueryWrapper<TfFinanceSettlement> wapper = new QueryWrapper();
		 wapper.eq("tffs_contract", contractnum);
		 BigDecimal settsur = financeService.getStatement(contractnum, applynum);
		 if(settsur.compareTo(BigDecimal.ZERO) > 0){
			 //结算 - 已付
		 	return BigDecimalUtil.safeSubtract(false,settsur,alreadyAmount);
		 }else{
			 //产值 - 已付
			 BigDecimal repamount = financeService.getcostobj(contract.getTfcProjectnum());
			 if (repamount.compareTo(BigDecimal.ZERO) == 0) {
				 //请示金额减去已付金额
				 return BigDecimalUtil.safeSubtract(false,contract.getTfcAmount(),alreadyAmount);
			 } else {
				 //产值减去已付
				 return BigDecimalUtil.safeSubtract(false,repamount,alreadyAmount);//返回产值上报金额
			 }
		 }
	 }



		 /**
        * 导出excel
        *
        * @param request
        * @param tfFinanceReport
        */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceReport tfFinanceReport) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfFinanceReport> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceReport, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfFinanceReport> queryList = tfFinanceReportService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfFinanceReport> tfFinanceReportList = new ArrayList<TfFinanceReport>();
      if(oConvertUtils.isEmpty(selections)) {
          tfFinanceReportList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfFinanceReportList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfFinanceReportPage> pageList = new ArrayList<TfFinanceReportPage>();
      for (TfFinanceReport main : tfFinanceReportList) {
          TfFinanceReportPage vo = new TfFinanceReportPage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "产值上报列表");
      mv.addObject(NormalExcelConstants.CLASS, TfFinanceReportPage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("产值上报数据", "导出人:"+sysUser.getRealname(), "产值上报"));
      mv.addObject(NormalExcelConstants.DATA_LIST, pageList);
      return mv;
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
      MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
      Map<String, MultipartFile> fileMap = multipartRequest.getFileMap();
      for (Map.Entry<String, MultipartFile> entity : fileMap.entrySet()) {
          MultipartFile file = entity.getValue();// 获取上传文件对象
          ImportParams params = new ImportParams();
          params.setTitleRows(2);
          params.setHeadRows(1);
          params.setNeedSave(true);
          try {
              List<TfFinanceReportPage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfFinanceReportPage.class, params);
              for (TfFinanceReportPage page : list) {
                  TfFinanceReport po = new TfFinanceReport();
                  BeanUtils.copyProperties(page, po);
                  tfFinanceReportService.saveMain(po, page.getTfCostobjectList());
              }
              return Result.ok("文件导入成功！数据行数:" + list.size());
          } catch (Exception e) {
              log.error(e.getMessage(),e);
              return Result.error("文件导入失败:"+e.getMessage());
          } finally {
              try {
                  file.getInputStream().close();
              } catch (IOException e) {
                  e.printStackTrace();
              }
          }
      }
      return Result.ok("文件导入失败！");
    }

}
