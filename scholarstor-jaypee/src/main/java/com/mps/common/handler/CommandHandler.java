package com.mps.common.handler;

import java.util.Iterator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.mps.book.bo.IBookChecker;
import com.mps.book.model.BookResourceBean;
import com.mps.common.bo.IChecker;
import com.mps.common.enums.ResourceStrategyStatus;
import com.mps.common.model.ResourceBean;
import com.mps.common.model.SessionTrackingObject;

@Service("handler")
public class CommandHandler {

	private List<IChecker> handlerCommands;

	public void init(List<IChecker> commands) {
		handlerCommands = commands;
	}

	public int doCommands(SessionTrackingObject sto, ResourceBean resourceBean) {
		int checker = 0;

		Iterator<IChecker> iter = handlerCommands.iterator();
		while (iter.hasNext()) {
			IChecker command = iter.next();
			checker = command.execute(sto, resourceBean);
			if (ResourceStrategyStatus.NOCHECKER.getStrategyStatus() != checker) {
				break;
			}
		}

		return checker;
	}

	// Book Checker Impl

	private List<IBookChecker> bookHandlerCommands;

	public void initBookHandler(List<IBookChecker> commands) {
		bookHandlerCommands = commands;
	}

	public int doBookCommands(SessionTrackingObject sto, BookResourceBean bookResourceBean) {
		int checker = 0;

		Iterator<IBookChecker> iter = bookHandlerCommands.iterator();
		while (iter.hasNext()) {
			IBookChecker command = iter.next();
			checker = command.execute(sto, bookResourceBean);
			if (ResourceStrategyStatus.NOCHECKER.getStrategyStatus() != checker) {
				break;
			}
		}

		return checker;
	}

}
