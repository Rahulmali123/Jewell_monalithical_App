package com.jewell.service;

import java.util.List;

import com.jewell.dto.KaragirWorkDto;



public interface KaragirWorkService {

//	KaragirWorkDto saveWork(KaragirWorkDto dto);

	KaragirWorkDto updateWork(Long id, KaragirWorkDto dto);

	List<KaragirWorkDto> getAllWork();

	KaragirWorkDto getWorkById(Long id);

	void deleteWork(Long id);

	/**
	 * ......... 💡 What is Karagir Ledger?
	 * 
	 * It tracks complete gold movement + money per Karagir
	 * 
	 * 📊 It answers:
	 * 
	 * कितना gold दिया?
	 * 
	 * कितना वापस आया?
	 * 
	 * कितना wastage हुआ?
	 * 
	 * कितने पैसे देने हैं?
	 * 
	 * 🧠 Ledger Formula (IMPORTANT)
	 * 
	 * For each Karagir:
	 * 
	 * Total Issue Weight = SUM(issueWeight) 
	 * Total Return Weight = SUM(returnWeight)
	 * Total Wastage = Issue - Return 
	 * Total Labour = SUM(labourCharge)
	 **/

}
