<template>
  <section class="choice-wrapper">
    <slot></slot>
  </section>
</template>
<script>
import { SEARCH_NO_RESULT_TEXT } from "../../plugins/constant";

import "choices.js/public/assets/styles/choices.css";
import Choices from "choices.js/public/assets/scripts/choices.js";

export default {
  props: {
    options: Object
  },
  data() {
    return {
      selectedIndex: null
    };
  },
  methods: {
    setSelected: function(index) {
      this.selectedIndex = index;
      this.options.choices[index]["selected"] = true;
    },
    clearSelected: function() {
      if(this.selectedIndex) {
        delete this.options.choices[this.selectedIndex].selected;
      }
    },
    setSelectedValue: function() {
      let value;
      let choicesLength;
      let choices;
      if (!this.options || !this.options.choices) {
        return;
      }
      choices = this.options.choices;
      choicesLength = this.options.choices.length;
      value = this.options.selectedValue;
      if (value === undefined) {
        this.setSelectedDefault();
        return;
      }
      for (let index = 0; index < choicesLength; index ++) {
        if (choices[index].value == value) {
          this.setSelected(index);
          break;
        }
      }
    },
    setSelectedDefault: function() {
      if (this.options.choices) {
        this.setSelected(0);
      }
    },
    setupDefaultOption() {
      let defaultOptions = {
        renderChoiceLimit: -1,
        shouldSort: false,
        itemSelectText: "",
        noResultsText: SEARCH_NO_RESULT_TEXT,
        searchFields: ["label"]
      };
      if (this.options) {
        this.$helper.extendProperties(defaultOptions, this.options);
      } else {
        this.options = defaultOptions;
      }
    },
    customTemplate() {
      let that = this;
      let templateCustom = function(strToEl) {
        let classNames = this.config.classNames;
        let itemSelectText = this.config.itemSelectText;
        let selectedIconHtml = that.options.customSelectedIcon
          ? that.options.customSelectedIcon
          : '';

        return {
          item: function(classNames, data) {
            return strToEl(
              `<div class="${
                classNames.item + " " + data.highlighted
                  ? classNames.highlightedState
                  : classNames.itemSelectable
              }"
                data-item
                data-id="${data.id}"
                data-value="${data.value}"
                ${data.active ? 'aria-selected="true"' : ""}
                ${data.disabled ? 'aria-disabled="true"' : ""}
                >
                ${selectedIconHtml}
                ${data.label}
                </div>`
            );
          },
          choice: function(classNames, data) {
            return strToEl(
              `<div
                class="${String(classNames.item) +
                  " " +
                  String(classNames.itemChoice) +
                  " " +
                  String(
                    data.disabled
                      ? classNames.itemDisabled
                      : classNames.itemSelectable
                  ) +
                  " " +
                  String(data.selected ? "data-choice-selected" : "")}"
                data-select-text="${String(itemSelectText)}"
                data-choice
                ${String(
                  data.disabled
                    ? 'data-choice-disabled aria-disabled="true"'
                    : "data-choice-selectable"
                )}
                data-id="${String(data.id)}"
                data-value="${String(data.value)}"
                ${String(
                  data.groupId > 0 ? 'role="treeitem"' : 'role="option"'
                )}
            >
                ${String(data.label)}
            </div>`
            );
          }
        };
      };

      this.options.callbackOnCreateTemplates = templateCustom;
    },
    setupOptions: function() {
      this.setupDefaultOption();
      this.customTemplate();
    },
    getSelectedValue: function() {
      return this.$choice.getValue().value;
    },
    getSelectedLabel: function() {
      return this.$choice.getValue().label;
    }
  },
  computed: {
    choiceElement: function() {
      return this.$el.firstChild;
    }
  },
  created() {},
  mounted() {
    let that = this;
    this.setupOptions();
    this.$choice = new Choices(that.choiceElement, that.options);
  },
  watch: {
    'options.seltectedValue': {
      immediate: true,
      handler() {
        this.setSelectedValue();
      }
    }
  }
};
</script>
<style>
.choice-wrapper .choices__inner {
  border: none !important;
  border-radius: 0;
  transition: all 0.2s;
  border-radius: 4px;
}
.choice-wrapper .choices__input {
  padding-left: 15px !important;
}
.choice-wrapper .choices__list--dropdown {
  box-shadow: 5px 10px 20px 0 rgba(34, 36, 38, 0.2),
    -5px 10px 20px 0 rgba(34, 36, 38, 0.2);
  border-radius: 3px;
  border: 1px solid #d4d4d5;
}
.choice-wrapper .choices__item.choices__item--selectable {
  display: flex;
  align-items: flex-end;
  line-height: 1;
}
.choice-wrapper .choices__list.choices__list--dropdown {
  transform: scale(0.9);
  opacity: 0;
  transition: opacity ease-out 0.15s, transform ease-out 0.15s;
  margin-top: .25rem;
}
.choice-wrapper .choices__list.choices__list--single > div {
  display: flex;
}
.choice-wrapper .choices__list.choices__list--dropdown.is-active {
  transform: scale(1);
  opacity: 1;
}
.choice-wrapper .choices__inner {
  padding-bottom: 4px !important;
  min-height: 40px !important;
  background: #fff !important;
}
.choice-wrapper .choices__item.choices__item--choice {
  line-height: 1.4;
}
.choice-wrapper .choices__item--choice.data-choice-selected {
  background: #ddd;
}
.choice-wrapper .is-focused .choices__inner {
  border: 1px solid var(--primary-color);
}
.choice-wrapper .choices__list .choices__item.choices__item--choice {
  border-bottom: 1px solid #f0f0f0;
  padding: 11px 15px;
  color: var(--text-main-color);
  font-size: 0.9em;
  word-break: break-word;
}
.choice-wrapper .choices__item--choice.has-no-results {
  color: var(--text-thin-color) !important;
}
</style>
<style scoped></style>
