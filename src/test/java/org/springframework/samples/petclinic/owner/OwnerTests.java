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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for {@link Owner}.
 */
class OwnerTests {

	private Owner owner;

	@BeforeEach
	void setup() {
		owner = new Owner();
		owner.setId(1);
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		owner.setAddress("110 W. Liberty St.");
		owner.setCity("Madison");
		owner.setTelephone("6085551023");
	}

	@Test
	void shouldGetPetByName() {
		Pet pet = new Pet();
		pet.setName("Buddy");
		owner.addPet(pet);

		assertThat(owner.getPet("Buddy")).isNotNull();
		assertThat(owner.getPet("buddy")).isNotNull();
		assertThat(owner.getPet("Unknown")).isNull();
	}

	@Test
	void shouldGetPetByNameIgnoringNew() {
		Pet newPet = new Pet();
		newPet.setName("NewPet");
		owner.addPet(newPet);

		assertThat(owner.getPet("NewPet", false)).isNotNull();
		assertThat(owner.getPet("NewPet", true)).isNull();

		Pet savedPet = new Pet();
		savedPet.setName("SavedPet");
		owner.addPet(savedPet);
		savedPet.setId(5);

		assertThat(owner.getPet("SavedPet", true)).isNotNull();
	}

	@Test
	void shouldReturnNullForPetWithNullName() {
		Pet pet = new Pet();
		owner.addPet(pet);

		assertThat(owner.getPet("anything")).isNull();
	}

	@Test
	void shouldGetPetById() {
		Pet pet = new Pet();
		pet.setName("Max");
		owner.addPet(pet);
		pet.setId(10);

		assertThat(owner.getPet(Integer.valueOf(10))).isNotNull();
		assertThat(owner.getPet(Integer.valueOf(10)).getName()).isEqualTo("Max");
		assertThat(owner.getPet(Integer.valueOf(999))).isNull();
	}

	@Test
	void shouldReturnNullForNewPetById() {
		Pet newPet = new Pet();
		newPet.setName("NewPet");
		owner.addPet(newPet);

		assertThat(owner.getPet(Integer.valueOf(1))).isNull();
	}

	@Test
	void shouldNotAddExistingPet() {
		Pet pet = new Pet();
		pet.setName("Buddy");
		owner.addPet(pet);
		pet.setId(5);

		int sizeBeforeAdd = owner.getPets().size();
		owner.addPet(pet);
		assertThat(owner.getPets()).hasSize(sizeBeforeAdd);
	}

	@Test
	void shouldAddVisitToPet() {
		Pet pet = new Pet();
		pet.setName("Max");
		owner.addPet(pet);
		pet.setId(10);

		Visit visit = new Visit();
		visit.setDescription("checkup");
		owner.addVisit(10, visit);

		assertThat(owner.getPet(Integer.valueOf(10)).getVisits()).hasSize(1);
	}

	@Test
	void shouldThrowWhenAddVisitWithNullPetId() {
		assertThatThrownBy(() -> owner.addVisit(null, new Visit())).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldThrowWhenAddVisitWithNullVisit() {
		assertThatThrownBy(() -> owner.addVisit(10, null)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldThrowWhenAddVisitWithInvalidPetId() {
		assertThatThrownBy(() -> owner.addVisit(999, new Visit())).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldReturnToString() {
		String result = owner.toString();
		assertThat(result).contains("George");
		assertThat(result).contains("Franklin");
		assertThat(result).contains("Madison");
	}

}
