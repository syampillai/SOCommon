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
 * Address implementation for New Zealand, including RD or suburb details and postal-code formatting.
 * A town or city is required, and a street number is required unless the address uses a PO box.
 *
 * @author Syam
 */
public class NZAddress extends XXAddress {

    NZAddress() {
        super();
    }

    @Override
    boolean parse() throws SOException {
        if(getAreaName().isBlank()) {
            throw new SOException(getAreaCaption() + " is mandatory");
        }
        if(poBox == 0) {
            String s = getStreetName();
            if(s.isBlank()) {
                throw new SOException("Street name is mandatory when no PO Box is specified");
            } else if(!Character.isDigit(s.charAt(0))) {
                throw new SOException("Street name should contain street number");
            }
            if(lines[0].isEmpty()) {
                throw new SOException("RD / Suburb name is mandatory");
            }
        } else {
            if(lines[0].isEmpty()) {
                throw new SOException("Box lobby name is mandatory");
            }
        }
        return super.parse();
    }

    @Override
    public String getLineCaption(int index) {
        if(index == 0) return "RD / Suburb Name";
        return super.getLineCaption(index);
    }

    @Override
    public int getExtraLines() {
        return 1;
    }

    /**
     * Sets the rural delivery number for this address.
     *
     * @param rd rural delivery number, or {@code 0} to clear it
     */
    public void setRD(int rd) {
        lines[0] = rd == 0 ? "" : String.valueOf(rd);
    }

    /**
     * Gets the rural delivery number for this address.
     *
     * @return the rural delivery number, or {@code 0} if none is set
     */
    public int getRD() {
        String s = lines[0];
        return s == null || s.isEmpty() ? 0 : (StringUtility.isDigit(s) ? Integer.parseInt(s) : 0);
    }

    /**
     * Sets the suburb or rural delivery details for this address.
     * A value beginning with {@code "RD "} is stored as a rural delivery number.
     *
     * @param suburb suburb name or rural delivery details
     */
    public void setSuburb(String suburb) {
        if(suburb == null) suburb = "";
        if(suburb.toUpperCase().startsWith("RD ")) {
            lines[0] = suburb.substring(3);
        } else {
            lines[0] = suburb;
        }
    }

    /**
     * Gets the suburb name or rural delivery details for this address.
     *
     * @return suburb name, or the rural delivery details prefixed with {@code "RD "}
     */
    public String getSuburb() {
        int rd = getRD();
        return rd == 0 ? lines[0] : ("RD " + rd);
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
        return "PO Box";
    }

    @Override
    String postalCodePrefix() {
        return getCity() + " ";
    }

    @Override
    int poBoxPosition() {
        return 0;
    }

    @Override
    public String getAreaCaption() {
        return "Town/city";
    }

    @Override
    protected boolean allowBlankApartment() {
        return true;
    }

    @Override
    String apartmentName(String prefix) {
        return apartmentName;
    }

    @Override
    protected void add(List<String> lines, String apartmentName, String buildingName, String streetName) {
        AUAddress.add(lines, apartmentName, buildingName, streetName, poBox);
    }

    @Override
    protected void arrangeLines(ArrayList<String> lines) {
        if(lines.size() >= 3) {
            lines.set(lines.size() - 3, getSuburb());
        }
        if(lines.size() >= 2) {
            lines.set(lines.size() - 2, getCity() + " " + postalCode);
        }
    }
}
