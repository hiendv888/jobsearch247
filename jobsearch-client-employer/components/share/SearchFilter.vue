<template>
  <div class="search-top-bar-wrapper block-wrapper">
    <div class="search-top-bar flex" :class="{ shadow: isShadow }">
      <div class="input-search-wrapper position-relative">
        <input
          type="text"
          class="input-search"
          :placeholder="inputJob.placeholder"
          v-model="inputJob.value"
        />
      </div>
      <div class="select-job-wrapper position-relative">
        <Choice ref="choiceJob" :options="choiceJob.options">
          <select id="select-job"></select>
        </Choice>
      </div>
      <div class="select-salary-wrapper position-relative">
        <Choice ref="choiceSalary" :options="choiceSalary.options">
          <select id="select-salary"></select>
        </Choice>
      </div>
      <div class="action-wrapper">
        <button type="button" class="btn-submit" @click="submitSearch">
          <img class="search-icon" src="img/search-icon-white.svg" />
        </button>
      </div>
    </div>
  </div>
</template>
<script>

import {
  CONTEXT_PATH_SEARCH,
  INPUT_JOB_PLACEHOLDER_TEXT,
  CHOICE_JOB_PLACEHOLDER_TEXT,
  QUERY_PARAM_KEY,
  QUERY_PARAM_JOB_LABEL,
  QUERY_PARAM_JOB_VALUE,
  QUERY_PARAM_SALARY_LABEL,
  QUERY_PARAM_SALARY_VALUE
} from "../../plugins/constant";

import Choice from "../base/BaseChoice";

import JobChoices from "./job_choices";
import SalaryChoices from "./salary_choices";

export default {
  components: { Choice },
  props: {
    isShadow: Boolean
  },
  data() {
    let that = this;
    return {
      choiceJob: {
        options: {
          choices: JobChoices.items,
          selectedValue: that.$route.query[QUERY_PARAM_JOB_VALUE],
          searchPlaceholderValue: CHOICE_JOB_PLACEHOLDER_TEXT,
          customSelectedIcon:
            '<img class="search-filter-icon" src="img/work-icon.svg"/>'
        }
      },
      choiceSalary: {
        options: {
          choices: SalaryChoices.items,
          selectedValue: that.$route.query[QUERY_PARAM_SALARY_VALUE],
          searchEnabled: false,
          customSelectedIcon:
            '<img class="search-filter-icon" src="img/salary-icon.svg"/>'
        }
      },
      inputJob: {
        placeholder: INPUT_JOB_PLACEHOLDER_TEXT,
        value: this.$route.query[QUERY_PARAM_KEY] || ''
      }
    };
  },
  methods: {
    submitSearch() {
      let dataSearch = {};

      dataSearch[QUERY_PARAM_KEY] = this.inputJob.value;
      dataSearch[
        QUERY_PARAM_JOB_LABEL
      ] = this.$refs.choiceJob.getSelectedLabel();
      dataSearch[
        QUERY_PARAM_SALARY_LABEL
      ] = this.$refs.choiceSalary.getSelectedLabel();

      dataSearch[
        QUERY_PARAM_JOB_VALUE
      ] = this.$refs.choiceJob.getSelectedValue();
      dataSearch[
        QUERY_PARAM_SALARY_VALUE
      ] = this.$refs.choiceSalary.getSelectedValue();

      this.$router.push(
        CONTEXT_PATH_SEARCH + "?" + this.$helper.serializeObj(dataSearch)
      );
    }
  },
  created() {},
  mounted() {},
  watch: {
    "$route.query": function() {
      // window.location.reload();
    }
  },
  beforeDestroy() {
    this.$refs.choiceJob.clearSelected();
    this.$refs.choiceSalary.clearSelected();
  }
};
</script>
<style>
.search-top-bar-wrapper .choices__list--dropdown {
  margin-top: 5px;
}
.search-top-bar-wrapper .search-filter-icon {
  height: 16px;
  margin-right: 10px;
}
</style>
<style scoped>
.search-top-bar-wrapper {
  padding-top: 20px;
  padding-bottom: 20px;
}
.search-top-bar {
  background: #fff;
  padding: 4px;
  border-radius: 5px;
}
.search-top-bar.shadow {
  box-shadow: 1px 2px 6px #e5e5e5, -1px -2px 6px #e5e5e5;
}
.input-search {
  width: 100%;
  height: 40px;
  padding: 0 15px 0 37px;
  line-height: 1;
  font-size: 0.95em;
  transition: none;
}
.input-search:focus {
  border: none;
}
.input-search-wrapper::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 12px;
  width: 14px;
  height: 30px;
  transform: translateY(-50%);
  background-image: url("../../static/img/search-icon.svg");
  background-size: 100% 100%;
}
.input-search-wrapper {
  width: 32.4%;
}
.select-job-wrapper {
  width: 39.6%;
}
.select-salary-wrapper {
  width: 28%;
}
.input-search-wrapper:after,
.select-job-wrapper:after,
.select-salary-wrapper:after {
  content: "";
  position: absolute;
  right: 0;
  top: 25%;
  width: 1px;
  height: 50%;
  background: gray;
  background: #d8d8d8;
}
.action-wrapper {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  margin: 0 5px 0 9px;
}
.btn-submit {
  background: var(--primary-color);
  padding: 8px 20px;
  line-height: 1;
  border-radius: 4px;
  border: 1px solid #ed7c03;
}
.search-icon {
  width: 16px;
}
@media (max-width: 1023px) {
  .search-top-bar {
    flex-direction: column;
  }
  .input-search-wrapper,
  .select-job-wrapper {
    border-bottom: 1px solid #ebebeb;
  }
  .input-search-wrapper,
  .select-job-wrapper,
  .select-salary-wrapper {
    width: 100%;
    padding: 2px 0;
  }
  .input-search-wrapper::after,
  .select-job-wrapper::after {
    display: none;
  }
  .btn-submit {
    width: 100%;
    max-width: 400px;
  }
  .action-wrapper {
    margin: 5px;
  }
}
</style>
