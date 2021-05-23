package org.jeecg.modules.finance.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.*;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.vo.TfLoanPage;
import org.jeecg.modules.finance.vo.TfNuclearAccountsPage;
import org.jeecg.modules.finance.vo.TfReimbursementPage;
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

 /**
 * @Description: 决算
 * @Author: jeecg-boot
 * @Date:   2021-04-18
 * @Version: V1.0
 */
@Api(tags="决算")
@RestController
@RequestMapping("/finance/tfFinalaccounts")
@Slf4j
public class TfFinalaccountsController extends JeecgController<TfFinalaccounts, ITfFinalaccountsService> {
    @Autowired
	private ITfFinalaccountsService tfFinalaccountsService;
	@Autowired
	private IFinanceService financeService;

	/**
	 * 分页列表查询
	 *
	 * @param tfFinalaccounts
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "决算-分页列表查询")
	@ApiOperation(value="决算-分页列表查询", notes="决算-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfFinalaccounts tfFinalaccounts,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinalaccounts> queryWrapper = QueryGenerator.initQueryWrapper(tfFinalaccounts, req.getParameterMap());
		Page<TfFinalaccounts> page = new Page<TfFinalaccounts>(pageNo, pageSize);
		IPage<TfFinalaccounts> pageList = tfFinalaccountsService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinalaccounts
	 * @return
	 */
	@AutoLog(value = "决算-添加")
	@ApiOperation(value="决算-添加", notes="决算-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinalaccounts tfFinalaccounts) {
		tfFinalaccountsService.save(tfFinalaccounts);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfFinalaccounts
	 * @return
	 */
	@AutoLog(value = "决算-编辑")
	@ApiOperation(value="决算-编辑", notes="决算-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinalaccounts tfFinalaccounts) {
		tfFinalaccountsService.updateById(tfFinalaccounts);
		return Result.ok("编辑成功!");
	}

	 @AutoLog(value = "同步数据")
	 @ApiOperation(value="同步数据", notes="同步数据")
	 @GetMapping(value = "/sydata")
	 public Result<?> sydata( @RequestParam(name="year",required=false) Integer year,
							  HttpServletRequest req) {
		 Integer [] yeararr = new Integer[5];
		 yeararr[0] = 2017;
		 yeararr[1] = 2018;
		 yeararr[2] = 2019;
		 yeararr[3] = 2020;
		 yeararr[4] = 2021;
		 for (Integer y: yeararr) {
			 sydatas(y,req);
		 }
		 return Result.ok();
	 }




	 public  void sydatas( Integer year, HttpServletRequest req) {
		String YEARTOTAL = "yeartotal";
		GregorianCalendar calendar = new GregorianCalendar();
		//公司 项目  预算科目  月份/年度累计
		Map<String,Map<String,Map<String,Map<String, BigDecimal>>>> map = new HashMap<>();
		List<TfReimbursementPage> rpagelist = financeService.getReimbursementPage(year);
		for (TfReimbursementPage r: rpagelist) {
			String company = r.getCompany();
			String project = r.getProjectname();
			String month =  getMonth(calendar, r.getCreateTime());
			List<TfCostobject> list = r.getTfCostobjectList();
			for (TfCostobject costobj : list) {
				String budgetid = costobj.getTfcoBudget();
				if(!StringUtil.isNotEmpty(budgetid)){
					continue;
				}
				BigDecimal amount = costobj.getTfcoAmount();
				putdataPlus(map,company, project, budgetid, month, amount,YEARTOTAL);
			}
		}
		List<TfLoanPage> lpagelist = financeService.getloanPage(year);
		for (TfLoanPage l: 	lpagelist) {
			String company = l.getTflCompany();
			String project = l.getTflPname();
			String month =  getMonth(calendar, l.getCreateTime());
			List<TfCostobject> list = l.getTfCostobjectList();
			for (TfCostobject costobj : list) {
				String budgetid = costobj.getTfcoBudget();
				if(!StringUtil.isNotEmpty(budgetid)){
					continue;
				}
				BigDecimal amount = costobj.getTfcoAmount();
				putdataPlus(map,company, project, budgetid, month, amount,YEARTOTAL);
			}

		}
		List<TfNuclearAccountsPage> npagelist = financeService.getclearPage(year);
		for (TfNuclearAccountsPage n: 	npagelist) {
			String company = n.getTfnaCompany();
			String project = n.getTfnaPname();
			String month =  getMonth(calendar, n.getCreateTime());
			List<TfCostobject> list = n.getTfCostobjectList();
			for (TfCostobject costobj : list) {
				String budgetid = costobj.getTfcoBudget();
				if(!StringUtil.isNotEmpty(budgetid)){
					continue;
				}
				BigDecimal amount = costobj.getTfcoAmount();
				putdataLess(map,company, project, budgetid, month, amount,YEARTOTAL);
			}
		}
		List<Map<String,Object>> result = new ArrayList<>();
		for(Map.Entry<String,Map<String,Map<String,Map<String, BigDecimal>>>> comppanymap : map.entrySet()){
			for (Map.Entry<String,Map<String,Map<String, BigDecimal>>> projectmap: comppanymap.getValue().entrySet()){
				for (Map.Entry<String,Map<String, BigDecimal>> budgetmap :  projectmap.getValue().entrySet()){
					Map<String, BigDecimal>amountMap =  budgetmap.getValue();
					Map<String,Object> mp = new HashMap<>();
					mp.put("comppany", comppanymap.getKey());
					mp.put("project", projectmap.getKey());
					mp.put("budget", budgetmap.getKey());
					mp.putAll(amountMap);
					TfFinalaccounts account = new TfFinalaccounts();
					account.setId(UUID.randomUUID().toString().replaceAll("-",""));
					account.setCompany(comppanymap.getKey());
					account.setTffaProject(projectmap.getKey());
					account.setTffaSubject(budgetmap.getKey());
					for(Map.Entry<String,BigDecimal> amountmap: amountMap.entrySet()){
						String key = amountmap.getKey();
						BigDecimal amount = amountmap.getValue();
						if(key.equals("1")){
							account.setTffaJan(amount);
						}
						if(key.equals("2")){
							account.setTffaFeb(amount);
						}
						if(key.equals("3")){
							account.setTffaMar(amount);
						}
						if(key.equals("4")){
							account.setTffaApr(amount);
						}
						if(key.equals("5")){
							account.setTffaMar(amount);
						}
						if(key.equals("6")){
							account.setTffaJun(amount);
						}
						if(key.equals("7")){
							account.setTffaJul(amount);
						}
						if(key.equals("8")){
							account.setTffaAug(amount);
						}
						if(key.equals("9")){
							account.setTffaSep(amount);
						}
						if(key.equals("10")){
							account.setTffaOct(amount);
						}
						if(key.equals("11")){
							account.setTffaNov(amount);
						}
						if(key.equals("12")){
							account.setTffaDec(amount);
						}
						if(key.equals(YEARTOTAL)){
							account.setTffaTotal(amount);
						}
					}
					result.add(mp);
					account.setTffaYear(year);
					tfFinalaccountsService.save(account);
				}
			}
		}
		System.out.println(JSONArray.toJSON(result));
	 }



	 private void putdataPlus(Map<String, Map<String, Map<String, Map<String, BigDecimal>>>> map,
						  String company, String project, String budgetid, String month, BigDecimal amount, String yeartotal) {
		 Map<String, Map<String, Map<String, BigDecimal>>> companyMap = map.get(company);
//		 System.out.println("comppany:" + company + "-->project:" + project +"-->budgetid:" + budgetid);
		 if(StringUtil.isEmpty(company) || StringUtil.isEmpty(project) || StringUtil.isEmpty(budgetid)){
				return;
		 }
		 if(companyMap == null){
			companyMap = new HashMap<>();
		}
		Map<String, Map<String, BigDecimal>> projectMap = companyMap.get(project);
		if(projectMap == null){
			projectMap = new HashMap<>();
		}
		Map<String, BigDecimal> budgetMap =  projectMap.get(budgetid);
		if(budgetMap == null){
			budgetMap = new HashMap<>();
		}
		BigDecimal yeaAmount =  budgetMap.get(yeartotal);
		if(yeaAmount == null){
			yeaAmount = BigDecimal.ZERO;
		}
		BigDecimal monthAmount =  budgetMap.get(month);
		if(monthAmount == null){
			monthAmount = BigDecimal.ZERO;
		}
		monthAmount = BigDecimalUtil.safeAdd(monthAmount, amount);
		yeaAmount = BigDecimalUtil.safeAdd(yeaAmount, amount);
		budgetMap.put(month, monthAmount);
		budgetMap.put(yeartotal, yeaAmount);
		projectMap.put(budgetid, budgetMap);
		companyMap.put(project, projectMap);
		map.put(company,companyMap);
	 }

	 private void putdataLess(Map<String, Map<String, Map<String, Map<String, BigDecimal>>>> map,
							  String company, String project, String budgetid, String month, BigDecimal amount, String yeartotal) {
		 Map<String, Map<String, Map<String, BigDecimal>>> companyMap = map.get(company);
//		 System.out.println("Less:===>comppany:" + company + "-->project:" + project +"-->budgetid:" + budgetid);
		 if(StringUtil.isEmpty(company) || StringUtil.isEmpty(project) || StringUtil.isEmpty(budgetid)){
			 return;
		 }
		 if(companyMap == null){
			 companyMap = new HashMap<>();
		 }
		 Map<String, Map<String, BigDecimal>> projectMap = companyMap.get(project);
		 if(projectMap == null){
			 projectMap = new HashMap<>();
		 }
		 Map<String, BigDecimal> budgetMap =  projectMap.get(budgetid);
		 if(budgetMap == null){
			 budgetMap = new HashMap<>();
		 }
		 BigDecimal yeaAmount =  budgetMap.get(yeartotal);
		 if(yeaAmount == null){
			 yeaAmount = BigDecimal.ZERO;
		 }
		 BigDecimal monthAmount =  budgetMap.get(month);
		 if(monthAmount == null){
			 monthAmount = BigDecimal.ZERO;
		 }
		 monthAmount = BigDecimalUtil.safeSubtract(monthAmount, amount);
		 yeaAmount = BigDecimalUtil.safeSubtract(yeaAmount, amount);
		 budgetMap.put(month, monthAmount);
		 budgetMap.put(yeartotal, yeaAmount);
		 projectMap.put(budgetid, budgetMap);
		 companyMap.put(project, projectMap);
		 map.put(company,companyMap);
	 }


	 private void wapppereq(QueryWrapper<?> wapper) {
		 wapper.eq("flowstatus", Constants.FLOWABLE_PASS);
		 wapper.eq("current_year", LocalDate.now().getYear());
	 }

	 private String getMonth(GregorianCalendar calendar, Date date){
		 if(date == null){
		 	return DateUtils.getMonth() + "";
		 }
		 calendar.setTime(date);
		 return (calendar.get(Calendar.MONTH)+1) + "";
	 }


	 /**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "决算-通过id删除")
	@ApiOperation(value="决算-通过id删除", notes="决算-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfFinalaccountsService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "决算-批量删除")
	@ApiOperation(value="决算-批量删除", notes="决算-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfFinalaccountsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "决算-通过id查询")
	@ApiOperation(value="决算-通过id查询", notes="决算-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinalaccounts tfFinalaccounts = tfFinalaccountsService.getById(id);
		if(tfFinalaccounts==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinalaccounts);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFinalaccounts
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinalaccounts tfFinalaccounts) {
        return super.exportXls(request, tfFinalaccounts, TfFinalaccounts.class, "决算");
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
        return super.importExcel(request, response, TfFinalaccounts.class);
    }

}
