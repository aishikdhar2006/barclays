/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.utility;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;

/**
 * Shared pagination utilities used by controllers that display paginated lists.
 */
public final class PaginationHelper {

	public static final int DEFAULT_PAGE_SIZE = 5;

	private PaginationHelper() {
	}

	public static Pageable createPageRequest(int page) {
		return PageRequest.of(page - 1, DEFAULT_PAGE_SIZE);
	}

	public static void addPaginationAttributes(Model model, int page, Page<?> paginated) {
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
	}

}
