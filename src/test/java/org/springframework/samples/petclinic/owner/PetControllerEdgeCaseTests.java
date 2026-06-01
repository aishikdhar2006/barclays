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

package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Edge-case tests for {@link PetController} covering uncovered branches.
 */
@WebMvcTest(value = PetController.class,
		includeFilters = @ComponentScan.Filter(value = PetTypeFormatter.class, type = FilterType.ASSIGNABLE_TYPE))
@DisabledInNativeImage
@DisabledInAotMode
class PetControllerEdgeCaseTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private PetTypeRepository types;

	@BeforeEach
	void setup() {
		PetType cat = new PetType();
		cat.setId(3);
		cat.setName("hamster");
		given(this.types.findPetTypes()).willReturn(List.of(cat));
	}

	@Test
	void shouldThrowWhenOwnerNotFoundForNewPetForm() {
		given(this.owners.findById(999)).willReturn(Optional.empty());
		assertThatThrownBy(() -> mockMvc.perform(get("/owners/{ownerId}/pets/new", 999))).rootCause()
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Owner not found");
	}

	@Test
	void shouldThrowWhenOwnerNotFoundForEditPet() {
		given(this.owners.findById(999)).willReturn(Optional.empty());
		assertThatThrownBy(() -> mockMvc.perform(get("/owners/{ownerId}/pets/{petId}/edit", 999, 1))).rootCause()
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("Owner not found");
	}

	@Test
	void processUpdateFormWithDuplicateName() throws Exception {
		Owner owner = new Owner();
		Pet existingPet = new Pet();
		existingPet.setName("Buddy");
		owner.addPet(existingPet);
		existingPet.setId(TEST_PET_ID);

		Pet anotherPet = new Pet();
		anotherPet.setName("Max");
		owner.addPet(anotherPet);
		anotherPet.setId(2);

		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(owner));

		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, 2).param("name", "Buddy")
				.param("type", "hamster")
				.param("birthDate", "2015-02-12"))
			.andExpect(model().attributeHasErrors("pet"))
			.andExpect(model().attributeHasFieldErrors("pet", "name"))
			.andExpect(model().attributeHasFieldErrorCode("pet", "name", "duplicate"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	void processCreationFormWithFutureBirthDateAndNoType() throws Exception {
		Owner owner = new Owner();
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(owner));

		LocalDate futureDate = LocalDate.now().plusMonths(1);

		mockMvc
			.perform(post("/owners/{ownerId}/pets/new", TEST_OWNER_ID).param("name", "Betty")
				.param("birthDate", futureDate.toString()))
			.andExpect(model().attributeHasErrors("pet"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

	@Test
	void processUpdateFormWithFutureBirthDate() throws Exception {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setName("Buddy");
		owner.addPet(pet);
		pet.setId(TEST_PET_ID);

		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(owner));

		LocalDate futureDate = LocalDate.now().plusMonths(1);

		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/edit", TEST_OWNER_ID, TEST_PET_ID).param("name", "Buddy")
				.param("type", "hamster")
				.param("birthDate", futureDate.toString()))
			.andExpect(model().attributeHasErrors("pet"))
			.andExpect(model().attributeHasFieldErrors("pet", "birthDate"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"));
	}

}
