/*
 * Copyright (c) 2018-2026 Syam Pillai
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.storedobject.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Address implementation for Australia, including Australian state and postal-code formatting.
 * A street number is required unless the address uses a PO box.
 *
 * @author Syam
 */
public class AUAddress extends Address {

    private static final String[] states = {
        "ACT", "NSW", "NT", "QLD", "SA", "TAS", "VIC", "WA"
    };

    AUAddress() {
        super();
    }

    @Override
    boolean parse() throws SOException {
        if(getAreaName().isBlank()) {
            throw new SOException(getAreaCaption() + " name is mandatory");
        }
        if(poBox == 0) {
            String s = getStreetName();
            if(s.isBlank()) {
                throw new SOException("Street name is mandatory when no PO Box is specified");
            } else if(!Character.isDigit(s.charAt(0))) {
                throw new SOException("Street name should contain street number");
            }
        }
        lines[lines.length - 1] = match(lines[lines.length - 1], states);
        return super.parse();
    }

    @Override
    public int getExtraLines() {
        return 1;
    }

    /**
     * Sets the state using its index in the array returned by {@link #getStates()}.
     *
     * @param state index of the state
     */
    public void setState(int state) {
        lines[lines.length - 1] = "" + (state % states.length);
    }

    /**
     * Gets the Australian state abbreviations in the order used by this address.
     *
     * @return the state abbreviations
     */
    public static String[] getStates() {
        return states;
    }

    /**
     * Gets the index of the selected state in the array returned by {@link #getStates()}.
     *
     * @return the state index
     * @throws SOException if the stored state cannot be converted to an index
     */
    public int getState() throws SOException {
        return extractNumber(lines.length - 1);
    }

    /**
     * Gets the abbreviation of the selected state.
     *
     * @return the state abbreviation
     */
    public String getStateName() {
        return extractName(lines.length - 1, states);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isPostalCodeMandatory() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isNumericPostalCode() {
        return true;
    }

    /** {@inheritDoc} */
    @Override
    public int getPostalCodeMinLength() {
        return 4;
    }

    /** {@inheritDoc} */
    @Override
    public int getPostalCodeMaxLength() {
        return 4;
    }

    /** {@inheritDoc} */
    @Override
    public String getPOBoxName() {
        return "PO BOX";
    }

    @Override
    protected boolean isCountryUpperCase() {
        return true;
    }

    @Override
    String postalCodePrefix() {
        return getAreaName().toUpperCase() + " " + getStateName() + " ";
    }

    @Override
    int poBoxPosition() {
        return 0;
    }

    /** {@inheritDoc} */
    @Override
    public String getAreaCaption() {
        return "Suburb/Locality";
    }

    @Override
    protected boolean allowBlankApartment() {
        return true;
    }

    @Override
    String convert(int lineNumber) throws SOException {
        if(lineNumber == (lines.length - 1)) {
            return getAreaName().toUpperCase() + " " + getStateName() + " " + getPostalCode();
        }
        return super.convert(lineNumber);
    }

    @Override
    String apartmentName(String prefix) {
        return apartmentName;
    }

    @Override
    protected void add(List<String> lines, String apartmentName, String buildingName, String streetName) {
        add(lines, apartmentName, buildingName, streetName, poBox);
    }

    static void add(List<String> lines, String apartmentName, String buildingName, String streetName, int poBox) {
        if(poBox != 0) return;
        StringBuilder s = new StringBuilder(apartmentName);
        if(!buildingName.isBlank()) {
            if(!apartmentName.isBlank()) {
                s.append(" ");
            }
            s.append(buildingName);
        }
        if(!apartmentName.isBlank()) {
            s.append('/');
        }
        s.append(streetName);
        lines.add(s.toString());
    }

    @Override
    protected void arrangeLines(ArrayList<String> lines) {
        if(lines.size() > 2) {
            lines.remove(lines.size() - 3);
        }
    }
}
