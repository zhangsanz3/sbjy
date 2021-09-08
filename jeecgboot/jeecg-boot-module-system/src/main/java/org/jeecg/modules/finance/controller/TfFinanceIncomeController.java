package org.jeecg.modules.finance.controller;

import java.io.UnsupportedEncodingException;
import java.io.IOException;
import java.net.URLDecoder;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JSONObject;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.finance.entity.TfFinanceDeduction;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.service.ISysDepartService;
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
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfFinanceIncome;
import org.jeecg.modules.finance.vo.TfFinanceIncomePage;
import org.jeecg.modules.finance.service.ITfFinanceIncomeService;
import org.jeecg.modules.finance.service.ITfCostobjectService;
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
 * @Description: 收入
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="收入")
@RestController
@RequestMapping("/finance/tfFinanceIncome")
@Slf4j
public class TfFinanceIncomeController {
	@Autowired
	private ITfFinanceIncomeService tfFinanceIncomeService;
	@Autowired
	private ITfCostobjectService tfCostobjectService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ISysDepartService sysDepartService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceIncome
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "收入-分页列表查询")
	@ApiOperation(value="收入-分页列表查询", notes="收入-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceIncomeList")
	public Result<?> queryPageList(TfFinanceIncome tfFinanceIncome,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceIncome> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceIncome, req.getParameterMap());
		Page<TfFinanceIncome> page = new Page<TfFinanceIncome>(pageNo, pageSize);
		queryWrapper.orderByDesc("tffi_company","create_time");
		IPage<TfFinanceIncome> pageList = tfFinanceIncomeService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceIncomePage
	 * @return
	 */
	@AutoLog(value = "收入-添加")
	@ApiOperation(value="收入-添加", notes="收入-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceIncomePage tfFinanceIncomePage) {
		tfFinanceIncomePage.setCurrentYear(DateUtils.getYear()+"");
		TfFinanceIncome tfFinanceIncome = new TfFinanceIncome();
		BeanUtils.copyProperties(tfFinanceIncomePage, tfFinanceIncome);
//		String num = financeService.getNumX("JS",tfFinanceIncome.getTffiCompany(), tfFinanceIncome.getTffiPname(), StringUtil.getMoreOne(lastNum(tfFinanceIncome.getTffiCompany())));
		String num = createNum(tfFinanceIncome.getTffiCompany(), tfFinanceIncome.getTffiPname());
		tfFinanceIncome.setTffiNum(num);
		tfFinanceIncome.setFlowkey(financeService.getshortflowkey(tfFinanceIncome.getTffiCompany(),Constants.INCOME));
		tfFinanceIncomeService.saveMain(tfFinanceIncome, tfFinanceIncomePage.getTfCostobjectList());
		return Result.ok("添加成功！");
	}

	 private String createNum(String companyId , String projectd){
		 SysDepart depart = sysDepartService.getById(companyId);
		 return depart.getShortname() + "-" + financeService.getprojectCode(projectd) +"-JS-" + DateUtils.getYear() + "-" + DateUtils.getMonth() + "-" + StringUtil.getMoreOne(lastNum(companyId));
	 }

	 private String lastNum(String companyId) {
		 Map m = tfFinanceIncomeService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfFinanceIncome> wapper = new QueryWrapper<>();
		 wapper.eq("tffi_company",company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tffi_num, 6)) as num");
//		 wapper.select("max(tffi_num) as num");
		 return wapper;
	 }

	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfFinanceIncome tfFinanceIncome) {
		 tfFinanceIncomeService.updateById(tfFinanceIncome);
		 tfFinanceIncome = tfFinanceIncomeService.getById(tfFinanceIncome.getId());//出纳
		 financeService.addCashierTodo(tfFinanceIncome.getTffiAmount(), tfFinanceIncome.getBsncode(), tfFinanceIncome.getTffiCompany(), tfFinanceIncome.getTffiTitle(), tfFinanceIncome.getTffiNum(),tfFinanceIncome.getId());
		 //提醒
		 if(tfFinanceIncome.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 financeService.tipmsg(tfFinanceIncome.getId(),tfFinanceIncome.getTffiNum(),tfFinanceIncome.getTffiTitle(),tfFinanceIncome.getCreateBy(),tfFinanceIncome.getBsncode(),null);
		 }

		 return Result.ok("成功!");
	 }


	 /**
	 *  编辑
	 *
	 * @param tfFinanceIncomePage
	 * @return
	 */
	@AutoLog(value = "收入-编辑")
	@ApiOperation(value="收入-编辑", notes="收入-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceIncomePage tfFinanceIncomePage) {
		TfFinanceIncome tfFinanceIncome = new TfFinanceIncome();
		BeanUtils.copyProperties(tfFinanceIncomePage, tfFinanceIncome);
		TfFinanceIncome tfFinanceIncomeEntity = tfFinanceIncomeService.getById(tfFinanceIncome.getId());
		if(tfFinanceIncomeEntity==null) {
			return Result.error("未找到对应数据");
		}
		tfFinanceIncomeService.updateMain(tfFinanceIncome, tfFinanceIncomePage.getTfCostobjectList());
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收入-通过id删除")
	@ApiOperation(value="收入-通过id删除", notes="收入-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceIncomeService.delMain(id);
		return Result.ok("删除成功!");
	}

	 /**
	  *
	  * @param req
	  * @return
	  */
	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfFinanceIncome tfFinanceIncomeEntity = tfFinanceIncomeService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", tfFinanceIncomeEntity.getTffiTitle());
		 map.put("projectname",tfFinanceIncomeEntity.getTffiPname());//项目名称
		 map.put("company",tfFinanceIncomeEntity.getTffiCompany());//公司名称
		 map.put("money",tfFinanceIncomeEntity.getTffiAmount());//金额
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfFinanceIncome tfFinanceIncomeEntity = tfFinanceIncomeService.getById(id);
		 return tfFinanceIncomeEntity;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfFinanceIncome lf = tfFinanceIncomeService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfFinanceIncomeService.saveOrUpdate(lf);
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
		 TfFinanceIncome lf = tfFinanceIncomeService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceIncomeService.saveOrUpdate(lf);
	 }

	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfFinanceIncome lf = tfFinanceIncomeService.getById(id);
//		 //入预决算对比
//		 String url = "/finance/tfApply/queryById?id="+id;//单据信息
//	 }


	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "收入-批量删除")
	@ApiOperation(value="收入-批量删除", notes="收入-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinanceIncomeService.delBatchMain(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功！");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收入-通过id查询")
	@ApiOperation(value="收入-通过id查询", notes="收入-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceIncome tfFinanceIncome = tfFinanceIncomeService.getById(id);
		if(tfFinanceIncome==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceIncome);

	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "预算科目通过主表ID查询")
	@ApiOperation(value="预算科目主表ID查询", notes="预算科目-通主表ID查询")
	@GetMapping(value = "/queryTfCostobjectByMainId")
	public Result<?> queryTfCostobjectListByMainId(@RequestParam(name="id",required=true) String id) {
		List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(id);
		return Result.ok(tfCostobjectList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceIncome
    */
    @RequestMapping(value = "/exportXls")
    @PermissionData(pageComponent = "finance/TfFinanceIncomeList")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceIncome tfFinanceIncome) {
      // Step.1 组装查询条件查询数据
      QueryWrapper<TfFinanceIncome> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceIncome, request.getParameterMap());
      LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

      //Step.2 获取导出数据
      List<TfFinanceIncome> queryList = tfFinanceIncomeService.list(queryWrapper);
      // 过滤选中数据
      String selections = request.getParameter("selections");
      List<TfFinanceIncome> tfFinanceIncomeList = new ArrayList<TfFinanceIncome>();
      if(oConvertUtils.isEmpty(selections)) {
          tfFinanceIncomeList = queryList;
      }else {
          List<String> selectionList = Arrays.asList(selections.split(","));
          tfFinanceIncomeList = queryList.stream().filter(item -> selectionList.contains(item.getId())).collect(Collectors.toList());
      }

      // Step.3 组装pageList
      List<TfFinanceIncomePage> pageList = new ArrayList<TfFinanceIncomePage>();
      for (TfFinanceIncome main : tfFinanceIncomeList) {
          TfFinanceIncomePage vo = new TfFinanceIncomePage();
          BeanUtils.copyProperties(main, vo);
          List<TfCostobject> tfCostobjectList = tfCostobjectService.selectByMainId(main.getId());
          vo.setTfCostobjectList(tfCostobjectList);
          pageList.add(vo);
      }

      // Step.4 AutoPoi 导出Excel
      ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
      mv.addObject(NormalExcelConstants.FILE_NAME, "收入列表");
      mv.addObject(NormalExcelConstants.CLASS, TfFinanceIncomePage.class);
      mv.addObject(NormalExcelConstants.PARAMS, new ExportParams("收入数据", "导出人:"+sysUser.getRealname(), "收入"));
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
              List<TfFinanceIncomePage> list = ExcelImportUtil.importExcel(file.getInputStream(), TfFinanceIncomePage.class, params);
              for (TfFinanceIncomePage page : list) {
                  TfFinanceIncome po = new TfFinanceIncome();
                  BeanUtils.copyProperties(page, po);
                  tfFinanceIncomeService.saveMain(po, page.getTfCostobjectList());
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
