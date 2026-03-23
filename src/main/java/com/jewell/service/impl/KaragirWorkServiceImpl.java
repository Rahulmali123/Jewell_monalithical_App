package com.jewell.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jewell.dto.KaragirWorkDto;
import com.jewell.entity.KaragirWork;
import com.jewell.entity.Order;
import com.jewell.repo.KaragirWorkRepository;
import com.jewell.repo.OrderRepository;
import com.jewell.service.KaragirWorkService;

@Service
public class KaragirWorkServiceImpl implements KaragirWorkService {

    @Autowired
    private KaragirWorkRepository repo;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ModelMapper modelMapper;

    // =========================
    // ✅ COMPLETE WORK
    // =========================
    @Override
    public KaragirWorkDto updateWork(Long id, KaragirWorkDto dto) {

        KaragirWork work = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Work not found"));

        // ❌ Prevent duplicate completion
        if (work.getReturnDate() != null) {
            throw new RuntimeException("Work already completed");
        }

        // ❌ Validation
        if (dto.getReturnWeight() <= 0) {
            throw new RuntimeException("Return weight must be greater than 0");
        }

        if (dto.getReturnWeight() > work.getIssueWeight()) {
            throw new RuntimeException("Return weight cannot exceed issue weight");
        }

        // ✅ Set return weight
        work.setReturnWeight(dto.getReturnWeight());

        // ✅ Calculate wastage
        double wastage = work.getIssueWeight() - dto.getReturnWeight();
        work.setWastage(Math.max(wastage, 0));

        // ✅ Labour calculation (manual or auto)
        double labour;
        if (dto.getLabourCharge() > 0) {
            labour = dto.getLabourCharge();
        } else {
            double ratePerGram = 10; // configurable per gram
            labour = wastage * ratePerGram;
        }
        work.setLabourCharge(labour);

        // ✅ Set return date
        work.setReturnDate(LocalDate.now());

        // 💾 Save work
        KaragirWork updatedWork = repo.save(work);

        // =====================================================
        // 🔥 UPDATE LINKED ORDER BASED ON RETURNED GOLD
        // =====================================================
        if (work.getOrderId() != null) {

            Order order = orderRepository.findById(work.getOrderId())
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // ✅ Use actual returned gold weight
            double totalGoldWeight = work.getReturnWeight();       
            order.setTotalGoldWeight(totalGoldWeight);  // update order field

            // ✅ Gold amount based on returned weight
            double goldAmount = totalGoldWeight * order.getGoldRate();

            // ✅ Labour charge
            order.setLabourCharge(labour);

            // ✅ Final total = gold + labour
            order.setTotalAmount(goldAmount + labour);

            orderRepository.save(order);
        }
        // =====================================================

        return modelMapper.map(updatedWork, KaragirWorkDto.class);
    }

    // =========================
    // ✅ GET ALL WORK
    // =========================
    @Override
    public List<KaragirWorkDto> getAllWork() {
        return repo.findAll()
                .stream()
                .map(work -> modelMapper.map(work, KaragirWorkDto.class))
                .toList();
    }

    // =========================
    // ✅ GET WORK BY ID
    // =========================
    @Override
    public KaragirWorkDto getWorkById(Long id) {
        KaragirWork work = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Work not found"));

        return modelMapper.map(work, KaragirWorkDto.class);
    }

    // =========================
    // ✅ DELETE WORK
    // =========================
    @Override
    public void deleteWork(Long id) {

        KaragirWork work = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Work not found"));

        // ❌ Prevent delete if completed (optional safety)
        if (work.getReturnDate() != null) {
            throw new RuntimeException("Cannot delete completed work");
        }

        repo.deleteById(id);
    }
}